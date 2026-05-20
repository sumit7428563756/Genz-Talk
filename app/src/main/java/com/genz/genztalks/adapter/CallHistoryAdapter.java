package com.genz.genztalks.adapter;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.model.data.callHistoryData;
import com.genz.genztalks.network.ApiConstants;

import java.util.List;

public class CallHistoryAdapter extends RecyclerView.Adapter<CallHistoryAdapter.ViewHolder>{

    private List<callHistoryData> list;

    public CallHistoryAdapter(List<callHistoryData> list){
        this.list = list;
    }

    public List<callHistoryData> getCurrentList() {
        return list;
    }


    public void updateList(List<callHistoryData> newList){
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_call_history,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        callHistoryData data = list.get(position);

        String baseUrl = ApiConstants.IMAGE_BASE_URL;

        holder.itemView.setOnLongClickListener(v -> {
            generatePdf(v, data);
            return true;
        });

        // Names
        holder.txtNames.setText(data.getCallerName() + " → " + data.getReceiverName());

        // Details
        holder.txtType.setText("Type: " + data.getCallType());
        holder.txtStatus.setText("Status: " + data.getStatus());
        holder.txtDuration.setText("Duration: " + data.getDurationSeconds() + " sec");
        holder.txtCoins.setText("🪙 " + data.getEarningsCoins() + " Coins");
        holder.txtDate.setText(getTimeAgo(data.getStartedAt()));
        holder.source.setText("Source: " + data.getSource());
        holder.callId.setText(String.valueOf("Call ID: " +data.getCallId()));
        // Note
        if (data.getCreatorNote() != null && !data.getCreatorNote().isEmpty()) {
            holder.txtNote.setVisibility(View.VISIBLE);
            holder.txtNote.setText("Note: " + data.getCreatorNote());
        } else {
            holder.txtNote.setVisibility(View.GONE);
        }

        if (data.getFeedback() != null && !data.getFeedback().isEmpty()) {
            holder.feedback.setVisibility(View.VISIBLE);
            holder.feedback.setText("Feedback: " + data.getFeedback());
        } else {
            holder.feedback.setVisibility(View.GONE);
        }

        if (data.getRating() != null && !data.getRating().isEmpty()) {
            holder.rating.setVisibility(View.VISIBLE);
            holder.rating.setText("Ratings: " +  data.getRating()+" ⭐" );
        } else {
            holder.rating.setVisibility(View.GONE);
        }



        holder.copy.setOnClickListener(v -> {

            String callIdText = String.valueOf(data.getCallId());

            android.content.ClipboardManager clipboard =
                    (android.content.ClipboardManager) v.getContext()
                            .getSystemService(android.content.Context.CLIPBOARD_SERVICE);

            android.content.ClipData clip =
                    android.content.ClipData.newPlainText("Call ID", callIdText);

            clipboard.setPrimaryClip(clip);

            Toast.makeText(v.getContext(), "Call ID copied", Toast.LENGTH_SHORT).show();
        });

        // Glide Images
        Glide.with(holder.itemView.getContext())
                .load(baseUrl + data.getCallerAvatar())
                .placeholder(R.drawable.logo)
                .circleCrop()
                .into(holder.imgCaller);

        Glide.with(holder.itemView.getContext())
                .load(baseUrl + data.getReceiverAvatar())
                .placeholder(R.drawable.logo)
                .circleCrop()
                .into(holder.imgReceiver);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{


        ImageView imgCaller, imgReceiver,copy;
        TextView txtNames, txtType, txtStatus, txtDuration, txtCoins, txtDate, txtNote,source,callId,rating,feedback;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgCaller = itemView.findViewById(R.id.imgCaller);
            imgReceiver = itemView.findViewById(R.id.imgReceiver);
            txtNames = itemView.findViewById(R.id.txtNames);
            txtType = itemView.findViewById(R.id.txtType);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtDuration = itemView.findViewById(R.id.txtDuration);
            txtCoins = itemView.findViewById(R.id.txtCoins);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtNote = itemView.findViewById(R.id.txtNote);
            source = itemView.findViewById(R.id.source);
            copy = itemView.findViewById(R.id.imgCopy);
            callId = itemView.findViewById(R.id.callId);
            rating = itemView.findViewById(R.id.txtRating);
            feedback = itemView.findViewById(R.id.txtFeedback);
        }
    }


    private void generatePdf(View view, callHistoryData data) {

        android.graphics.pdf.PdfDocument pdfDocument =
                new android.graphics.pdf.PdfDocument();

        android.graphics.Paint paint = new android.graphics.Paint();

        android.graphics.pdf.PdfDocument.PageInfo pageInfo =
                new android.graphics.pdf.PdfDocument.PageInfo.Builder(300, 600, 1).create();

        android.graphics.pdf.PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        android.graphics.Canvas canvas = page.getCanvas();

        int x = 10, y = 25;

        paint.setTextSize(12);

        canvas.drawText("Call History Details", x, y, paint);
        y += 25;

        canvas.drawText("Call ID: " + data.getCallId(), x, y, paint);
        y += 20;

        canvas.drawText("Caller: " + data.getCallerName(), x, y, paint);
        y += 20;

        canvas.drawText("Receiver: " + data.getReceiverName(), x, y, paint);
        y += 20;

        canvas.drawText("Type: " + data.getCallType(), x, y, paint);
        y += 20;

        canvas.drawText("Status: " + data.getStatus(), x, y, paint);
        y += 20;

        canvas.drawText("Duration: " + data.getDurationSeconds() + " sec", x, y, paint);
        y += 20;

        canvas.drawText("Coins: " + data.getEarningsCoins(), x, y, paint);
        y += 20;

        canvas.drawText("Source: " + data.getSource(), x, y, paint);
        y += 20;

        if (data.getCreatorNote() != null) {
            canvas.drawText("Note: " + data.getCreatorNote(), x, y, paint);
        }

        pdfDocument.finishPage(page);

        savePdfToStorage(view, pdfDocument, data.getCallId());
    }


    private void savePdfToStorage(View view,
                                  android.graphics.pdf.PdfDocument pdfDocument,
                                  int callId) {

        android.content.ContentValues values = new android.content.ContentValues();
        values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,
                "Call_" + callId + ".pdf");
        values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,
                "application/pdf");
        values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                android.os.Environment.DIRECTORY_DOWNLOADS);

        android.content.ContentResolver resolver =
                view.getContext().getContentResolver();

        android.net.Uri uri =
                resolver.insert(android.provider.MediaStore.Files.getContentUri("external"), values);

        try {
            java.io.OutputStream outputStream = resolver.openOutputStream(uri);
            pdfDocument.writeTo(outputStream);
            outputStream.close();

            Toast.makeText(view.getContext(),
                    "PDF saved in Downloads",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(view.getContext(),
                    "Failed to save PDF",
                    Toast.LENGTH_SHORT).show();
        }

        pdfDocument.close();
    }
}