package com.genz.genztalks.activities.call;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.genz.genztalks.R;
import com.genz.genztalks.adapter.CallHistoryAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.callHistoryData;
import com.genz.genztalks.model.response.callHistoryResponse;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class callHistoryActivity extends BaseActivity {

    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private ImageView back,calendar,dots;
    private SwipeRefreshLayout swipeRefresh;
    private TextView txtDateRange;
    private ImageView btnClearDate,search;
    private LinearLayout emptyState;
    private List<callHistoryData> fullList = new ArrayList<>();
    private CallHistoryAdapter adapter;

    private String startDate = null;
    private String endDate = null;

    private MaterialCardView searchCard;

    private EditText editSearch;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_history);
        int bgColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(bgColor);
        getWindow().setNavigationBarColor(bgColor);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        recyclerView = findViewById(R.id.Recycler);
        progressBar = findViewById(R.id.progressBar5);
        back = findViewById(R.id.back);
        calendar = findViewById(R.id.calender);
        dots = findViewById(R.id.dots);
        txtDateRange = findViewById(R.id.txtDateRange);
        btnClearDate = findViewById(R.id.btnClearDate);
        emptyState = findViewById(R.id.emptyState);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        editSearch = findViewById(R.id.searchInput);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        search = findViewById(R.id.search);
        searchCard = findViewById(R.id.searchCard);

        dots.setOnClickListener(view -> {
            showBottomSheet();
        });

        search.setOnClickListener(v -> {
            if (searchCard.getVisibility() == View.VISIBLE) {
                searchCard.setVisibility(View.GONE);
            } else {
                searchCard.setVisibility(View.VISIBLE);
            }
        });


        editSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterByName(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        btnClearDate.setOnClickListener(v -> {

            startDate = null;
            endDate = null;

            txtDateRange.setText("All Time");
            btnClearDate.setVisibility(View.GONE);


            if (adapter != null) {
                adapter.updateList(fullList);
            }

            updateEmptyState();
        });

        back.setOnClickListener(v -> finish());

        calendar.setOnClickListener(v -> showDateRangePicker());

        swipeRefresh.setOnRefreshListener(() -> {
            refreshData();
        });
        callMarkCallApi();
        refreshData();
    }

    @Override
    protected void onResume() {
        super.onResume();

        refreshData();
    }



    private void refreshData() {
        swipeRefresh.setRefreshing(true);
        getCallHistory();
    }


    private void filterByName(String query) {

        if (fullList == null) return;

        if (query.isEmpty()) {
            adapter.updateList(fullList);
            updateEmptyState();
            return;
        }

        List<callHistoryData> filteredList = new ArrayList<>();

        for (callHistoryData data : fullList) {

            String caller = data.getCallerName() != null ? data.getCallerName().toLowerCase() : "";
            String receiver = data.getReceiverName() != null ? data.getReceiverName().toLowerCase() : "";

            if (caller.contains(query.toLowerCase()) ||
                    receiver.contains(query.toLowerCase())) {

                filteredList.add(data);
            }
        }

        adapter.updateList(filteredList);
        updateEmptyState();
    }



    private void showDateRangePicker() {

        com.google.android.material.datepicker.MaterialDatePicker.Builder<
                androidx.core.util.Pair<Long, Long>> builder =
                com.google.android.material.datepicker.MaterialDatePicker.Builder.dateRangePicker();

        builder.setTitleText("Select Date Range");

        com.google.android.material.datepicker.MaterialDatePicker<
                androidx.core.util.Pair<Long, Long>> picker = builder.build();

        picker.show(getSupportFragmentManager(), picker.toString());

        picker.addOnPositiveButtonClickListener(selection -> {

            if (selection.first != null && selection.second != null) {

                SimpleDateFormat apiFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

                startDate = apiFormat.format(new Date(selection.first));
                endDate = apiFormat.format(new Date(selection.second));

                String displayStart = displayFormat.format(new Date(selection.first));
                String displayEnd = displayFormat.format(new Date(selection.second));

                txtDateRange.setText(displayStart + " → " + displayEnd);
                btnClearDate.setVisibility(View.VISIBLE);


                filterDataByDateRange();

                Toast.makeText(this,
                        "Selected: " + startDate + " to " + endDate,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void filterDataByDateRange() {

        if (startDate == null || endDate == null || fullList == null) return;

        List<callHistoryData> filteredList = new ArrayList<>();

        try {

            java.text.SimpleDateFormat sdfDateTime =
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault());

            java.text.SimpleDateFormat sdfDate =
                    new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());

            Date start = sdfDate.parse(startDate);
            Date end = sdfDate.parse(endDate);

            // Include full end day
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(end);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 23);
            cal.set(java.util.Calendar.MINUTE, 59);
            cal.set(java.util.Calendar.SECOND, 59);
            end = cal.getTime();

            for (callHistoryData data : fullList) {

                if (data.getStartedAt() == null) continue;

                Date callDate = sdfDateTime.parse(data.getStartedAt());

                if (callDate != null &&
                        !callDate.before(start) &&
                        !callDate.after(end)) {

                    filteredList.add(data);
                }
            }

            adapter.updateList(filteredList);
            updateEmptyState();

            if (filteredList.isEmpty()) {
                Toast.makeText(this, "No data found for selected range", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Date parsing error", Toast.LENGTH_SHORT).show();
        }
    }


    public void showBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_layout7, null);
        dialog.setContentView(view);

        TextView download = view.findViewById(R.id.download);

        View clickDownload = view.findViewById(R.id.clickDownload);



        View.OnClickListener downloadClick = v -> {

            dialog.dismiss();

            if (adapter != null && adapter.getCurrentList() != null && !adapter.getCurrentList().isEmpty()) {
                generateFullPdf(adapter.getCurrentList());
            } else {
                Toast.makeText(this, "No data to export", Toast.LENGTH_SHORT).show();
            }
        };

        download.setOnClickListener(downloadClick);
        clickDownload.setOnClickListener(downloadClick);


        dialog.show();
    }


    private void generateFullPdf(List<callHistoryData> list) {

        android.graphics.pdf.PdfDocument pdfDocument = new android.graphics.pdf.PdfDocument();
        android.graphics.Paint paint = new android.graphics.Paint();

        int pageWidth = 595;
        int pageHeight = 842;

        int x = 40;
        int y = 50;

        android.graphics.pdf.PdfDocument.PageInfo pageInfo =
                new android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();

        android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        android.graphics.Canvas canvas = page.getCanvas();

        paint.setTextSize(14);
        paint.setFakeBoldText(true);

        canvas.drawText("Call History Report", x, y, paint);
        y += 30;

        paint.setTextSize(12);
        paint.setFakeBoldText(false);

        int itemSpacing = 20;

        for (int i = 0; i < list.size(); i++) {

            callHistoryData data = list.get(i);


            if (y > pageHeight - 100) {
                pdfDocument.finishPage(page);

                pageInfo = new android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, i + 1).create();
                page = pdfDocument.startPage(pageInfo);
                canvas = page.getCanvas();

                y = 50;
            }

            canvas.drawText("Call ID: " + data.getCallId(), x, y, paint);
            y += itemSpacing;

            canvas.drawText("Caller: " + data.getCallerName(), x, y, paint);
            y += itemSpacing;

            canvas.drawText("Receiver: " + data.getReceiverName(), x, y, paint);
            y += itemSpacing;

            canvas.drawText("Type: " + data.getCallType(), x, y, paint);
            y += itemSpacing;

            canvas.drawText("Status: " + data.getStatus(), x, y, paint);
            y += itemSpacing;

            canvas.drawText("Duration: " + data.getDurationSeconds() + " sec", x, y, paint);
            y += itemSpacing;

            canvas.drawText("Coins: " + data.getEarningsCoins(), x, y, paint);
            y += itemSpacing;

            canvas.drawText("Source: " + data.getSource(), x, y, paint);
            y += itemSpacing;

            if (data.getCreatorNote() != null && !data.getCreatorNote().isEmpty()) {
                canvas.drawText("Note: " + data.getCreatorNote(), x, y, paint);
                y += itemSpacing;
            }

            y += 15;
        }

        pdfDocument.finishPage(page);

        saveFullPdf(pdfDocument);
    }


    private void saveFullPdf(android.graphics.pdf.PdfDocument pdfDocument) {

        android.content.ContentValues values = new android.content.ContentValues();
        values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,
                "Call_History_Report.pdf");
        values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,
                "application/pdf");
        values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                android.os.Environment.DIRECTORY_DOWNLOADS);

        android.content.ContentResolver resolver = getContentResolver();

        android.net.Uri uri =
                resolver.insert(android.provider.MediaStore.Files.getContentUri("external"), values);

        try {
            java.io.OutputStream outputStream = resolver.openOutputStream(uri);
            pdfDocument.writeTo(outputStream);
            outputStream.close();

            Toast.makeText(this,
                    "PDF downloaded in Downloads",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this,
                    "Failed to save PDF",
                    Toast.LENGTH_SHORT).show();
        }

        pdfDocument.close();
    }


    private void callMarkCallApi() {

        viewModel.markCall().observe(this, resource -> {

            switch (resource.status) {

                case LOADING:
                    break;

                case SUCCESS:
                    break;

                case ERROR:
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(
                            this,
                            resource.message,
                            Toast.LENGTH_SHORT
                    ).show();
                    break;
            }
        });
    }
    private void getCallHistory(){

        viewModel.callHistory().observe(this, resource -> {

            if(resource == null) return;

            switch (resource.status){

                case LOADING:
                    if (!swipeRefresh.isRefreshing()) {
                        progressBar.setVisibility(View.VISIBLE);
                    }
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);

                    callHistoryResponse response = resource.data;

                    if(response != null){

                        if (adapter == null) {
                            adapter = new CallHistoryAdapter(response.getHistory());
                            recyclerView.setAdapter(adapter);
                        } else {
                            adapter.updateList(response.getHistory());
                        }

                        fullList = response.getHistory();
                    }

                    updateEmptyState();

                    break;

                case ERROR:

                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    updateEmptyState();
                    break;
            }

        });

    }

    private void updateEmptyState() {

        boolean isEmpty = adapter == null || adapter.getItemCount() == 0;

        if (emptyState != null) {
            emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        }

        if (swipeRefresh != null) {
            swipeRefresh.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
    }

}
