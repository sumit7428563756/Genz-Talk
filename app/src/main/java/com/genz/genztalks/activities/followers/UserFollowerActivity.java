package com.genz.genztalks.activities.followers;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.adapter.FollowersAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.response.GetFollowerResponse;
import com.genz.genztalks.network.MainViewModel;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class UserFollowerActivity extends BaseActivity {

    private ImageView back4;
    private RecyclerView followerRecycler;
    private ProgressBar progressBar;

    private MainViewModel viewModel;
    private FollowersAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private EditText text;
    private LinearLayout emptyState;

    private int userId;

    private  View followerShimmer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_follow);

        int themeBg = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(themeBg);
        getWindow().setNavigationBarColor(themeBg);

        text = findViewById(R.id.followInput);

        back4 = findViewById(R.id.back4);
        followerRecycler = findViewById(R.id.followerRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        emptyState = findViewById(R.id.emptyState);
        followerShimmer = findViewById(R.id.followerShimmer);

        progressBar = findViewById(R.id.Progressbar);

        userId = getIntent().getIntExtra("USER_ID", -1);


        if (userId == -1) {
            Toast.makeText(this, "Invalid user", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);



        adapter = new FollowersAdapter(this);

        followerRecycler.setLayoutManager(new LinearLayoutManager(this));
        followerRecycler.setAdapter(adapter);

        text.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
                updateEmptyState();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        back4.setOnClickListener(view -> onBackPressed());
        swipeRefresh.setOnRefreshListener(() -> {
            getFollowers();
        });
        getFollowers();
    }



    @Override
    protected void onResume() {
        super.onResume();
        getFollowers();
    }



    private void startShimmer(View root) {

        List<View> views = getAllChildren(root);

        for (View v : views) {
            if (v instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) v).startShimmer();
            }
        }
    }


    private List<View> getAllChildren(View v) {
        List<View> result = new ArrayList<>();

        if (!(v instanceof ViewGroup)) {
            result.add(v);
            return result;
        }

        ViewGroup vg = (ViewGroup) v;

        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            result.addAll(getAllChildren(child));
        }

        return result;
    }

    private void stopShimmer(View root) {
        List<View> views = getAllChildren(root);

        for (View v : views) {
            if (v instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) v).stopShimmer();
            }
        }
    }


    private void showFollowerShimmer() {
        if (followerShimmer.getVisibility() != View.VISIBLE) {
            followerShimmer.setVisibility(View.VISIBLE);
            startShimmer(followerShimmer);
        }
        followerRecycler.setVisibility(View.GONE);
    }

    private void hideFollowerShimmer() {
        stopShimmer(followerShimmer);
        followerShimmer.setVisibility(View.GONE);
        followerRecycler.setVisibility(View.VISIBLE);
    }

    private void getFollowers() {

        viewModel.getUserFollower(userId).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    showFollowerShimmer();
                    break;

                case SUCCESS:
                   hideFollowerShimmer();

                    if (swipeRefresh != null && swipeRefresh.isRefreshing()) {
                        swipeRefresh.setRefreshing(false);
                    }

                    GetFollowerResponse response = resource.data;

                    if (response != null && response.getFollowers() != null) {
                        adapter.setFollowers(response.getFollowers());
                    }
                    updateEmptyState();
                    break;

                case ERROR:
                  hideFollowerShimmer();

                    if (swipeRefresh != null && swipeRefresh.isRefreshing()) {
                        swipeRefresh.setRefreshing(false);
                    }
                    updateEmptyState();
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void updateEmptyState() {
        if (adapter == null || emptyState == null || followerRecycler == null) return;
        boolean empty = adapter.getItemCount() == 0;
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        followerRecycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
