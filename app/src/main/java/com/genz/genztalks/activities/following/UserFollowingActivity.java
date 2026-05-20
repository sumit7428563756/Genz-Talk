package com.genz.genztalks.activities.following;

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
import com.genz.genztalks.adapter.FollowingAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.response.GetFollowerResponse;
import com.genz.genztalks.model.response.GetFollowingResponse;
import com.genz.genztalks.network.MainViewModel;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class UserFollowingActivity extends BaseActivity {

    private ImageView back4;
    private RecyclerView followingRecycler;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private MainViewModel viewModel;
    private FollowingAdapter adapter;
    private int userId;
    private EditText text;
    private LinearLayout emptyState;

    private  View followerShimmer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_following);

        int themeBg = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(themeBg);
        getWindow().setNavigationBarColor(themeBg);

        text = findViewById(R.id.followInput);


        back4 = findViewById(R.id.back4);
        followingRecycler = findViewById(R.id.followingRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        emptyState = findViewById(R.id.emptyState);

        progressBar = findViewById(R.id.Progressbar);
        followerShimmer = findViewById(R.id.followerShimmer);

        userId = getIntent().getIntExtra("USER_ID", -1);

        Log.d("PROFILE_ACTIVITY", "Received userId = " + userId);
        if (userId == -1) {
            Toast.makeText(this, "Invalid user", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        adapter = new FollowingAdapter(this);

        followingRecycler.setLayoutManager(new LinearLayoutManager(this));
        followingRecycler.setAdapter(adapter);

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
            getFollowing();
        });
        getFollowing();
    }


    @Override
    protected void onResume() {
        super.onResume();
        getFollowing();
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
        followingRecycler.setVisibility(View.GONE);
    }

    private void hideFollowerShimmer() {
        stopShimmer(followerShimmer);
        followerShimmer.setVisibility(View.GONE);
        followingRecycler.setVisibility(View.VISIBLE);
    }



    private void getFollowing() {

        viewModel.getUserFollowing(userId).observe(this, resource -> {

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

                    GetFollowingResponse response = resource.data;

                    if (response != null && response.getFollowing() != null) {
                        adapter.setFollowing(response.getFollowing());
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
        if (adapter == null || emptyState == null || followingRecycler == null) return;
        boolean empty = adapter.getItemCount() == 0;
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        followingRecycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
