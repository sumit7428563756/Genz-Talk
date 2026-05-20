package com.genz.genztalks.activities.support;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class gtSupportActivity extends BaseActivity {

    private EditText etSubject, etDescription, etCallId;
    private Spinner spCategory;
    private MaterialButton btnSubmit;
    private ProgressBar progressBar;

    private MainViewModel viewModel;

    private TextView ticket;

    private ImageView back;

    String categorySelected = "other";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_support);
        int bgColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(bgColor);
        getWindow().setNavigationBarColor(bgColor);


        back = findViewById(R.id.postBack);
        etSubject = findViewById(R.id.etSubject);
        etDescription = findViewById(R.id.etDescription);
        etCallId = findViewById(R.id.etCallId);
        ticket = findViewById(R.id.tvMyTickets);

        spCategory = findViewById(R.id.spCategory);
        btnSubmit = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.Progress);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        back.setOnClickListener(v -> onBackPressed());
        ticket.setOnClickListener(view -> {
            startActivity(new Intent(this, myTicketActivity.class));
        });

        setupSpinner();

        btnSubmit.setOnClickListener(v -> submitTicket());
    }

    private void setupSpinner(){

        String[] categories = {
                "call_issue",
                "misconduct",
                "payment",
                "other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        );

        spCategory.setAdapter(adapter);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ((TextView) view).setTextColor(
                        ContextCompat.getColor(getApplicationContext(), R.color.auth_text_primary)
                );
                categorySelected = categories[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void submitTicket(){

        String subject = etSubject.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String callIdStr = etCallId.getText().toString().trim();

        Integer callId = null;

        if(!callIdStr.isEmpty()){
            callId = Integer.parseInt(callIdStr);
        }

        viewModel.supportTicket(subject, description, categorySelected, callId)
                .observe(this, response -> {

                    switch (response.status){

                        case LOADING:

                            progressBar.setVisibility(View.VISIBLE);

                            break;

                        case SUCCESS:

                            progressBar.setVisibility(View.GONE);

                            Toast.makeText(this,
                                    response.data.getMessage(),
                                    Toast.LENGTH_LONG).show();

                            finish();

                            break;

                        case ERROR:

                            progressBar.setVisibility(View.GONE);

                            Toast.makeText(this,
                                    response.message,
                                    Toast.LENGTH_LONG).show();

                            break;
                    }

                });
    }
}