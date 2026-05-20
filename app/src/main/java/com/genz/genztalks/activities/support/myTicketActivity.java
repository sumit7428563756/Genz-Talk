package com.genz.genztalks.activities.support;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.adapter.ticketAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.network.MainViewModel;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class myTicketActivity extends BaseActivity {

    private ProgressBar progressBar;
    private MainViewModel viewModel;
    private ImageView back;
    private RecyclerView recyclerView;
    private LinearLayout emptyState;

    ticketAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);
        int bgColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(bgColor);
        getWindow().setNavigationBarColor(bgColor);

        progressBar = findViewById(R.id.SaveProgress);
        recyclerView = findViewById(R.id.Recycler);
        back = findViewById(R.id.postBack);
        emptyState = findViewById(R.id.emptyState);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        back.setOnClickListener(v -> onBackPressed());

        getTickets();
    }

    private void getTickets() {

        viewModel.getSupportTickets().observe(this, response -> {

            switch (response.status) {

                case LOADING:

                    progressBar.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);

                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (response.data != null) {

                        adapter = new ticketAdapter(
                                response.data.getTickets()
                        );

                        recyclerView.setAdapter(adapter);
                    }

                    updateEmptyState();

                    break;

                case ERROR:

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this,
                            response.message,
                            Toast.LENGTH_SHORT).show();

                    updateEmptyState();

                    break;
            }

        });

    }

    private void updateEmptyState() {

        boolean isEmpty = adapter == null || adapter.getItemCount() == 0;

        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }
}