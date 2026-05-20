package com.genz.genztalks.activities.search;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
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
import com.genz.genztalks.adapter.SearchAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.response.SearchResponse;
import com.genz.genztalks.network.MainViewModel;


import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class searchActivity extends BaseActivity {

    private ImageView back3;
    private EditText searchEdt;
    private RecyclerView searchRecycler;
    private ProgressBar progressBar;

    private SearchAdapter adapter;
    private MainViewModel viewModel;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_search);
        setStatusBar(ContextCompat.getColor(this, R.color.auth_accent));
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.auth_bg_start));
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }

        back3 = findViewById(R.id.back3);
        searchEdt = findViewById(R.id.searchInput);
        searchRecycler = findViewById(R.id.searchRecycler);
        progressBar = findViewById(R.id.Progressbar);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        adapter = new SearchAdapter(this);
        searchRecycler.setLayoutManager(new LinearLayoutManager(this));
        searchRecycler.setAdapter(adapter);

        back3.setOnClickListener(view -> onBackPressed());

        searchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                if (runnable != null) {
                    handler.removeCallbacks(runnable);
                }

                runnable = () -> {
                    String query = charSequence.toString().trim();

                    if (query.isEmpty()) {
                        adapter.setData(null);
                        progressBar.setVisibility(View.GONE);
                        return;
                    }

                    getSearchUsers(query);
                };

                handler.postDelayed(runnable, 400);
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });
    }

    private void getSearchUsers(String q) {

        viewModel.getSearch(q, 20).observe(this, searchResource -> {

            if (searchResource == null) return;

            switch (searchResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    SearchResponse response = searchResource.data;

                    if (response != null && response.getUsers() != null) {
                        adapter.setData(response.getUsers());
                    } else {
                        adapter.setData(null);
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this,
                            searchResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
}
