package com.genz.genztalks.activities.waitlist;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.adapter.WaitlistAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class waitlistActivity extends BaseActivity {


    private MainViewModel viewModel;
    private ImageView back;

    private RecyclerView recyclerView;

    private ProgressBar progressBar;

    private SwipeRefreshLayout swipeRefresh;

    private WaitlistAdapter adapter;

    private LinearLayout emptyState;

    private String myStatus = "";

    private View waitlistShimmer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waitlist);

        int themeBg = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(themeBg);
        getWindow().setNavigationBarColor(themeBg);

        back = findViewById(R.id.back);
        progressBar = findViewById(R.id.Progressbar);
        waitlistShimmer = findViewById(R.id.waitlistShimmer);
        recyclerView = findViewById(R.id.waitListRecycler);
        emptyState = findViewById(R.id.emptyState);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        back.setOnClickListener(v -> onBackPressed());
        swipeRefresh = findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.auth_accent, R.color.auth_accent_alt);

        getMyProfile();


        swipeRefresh.setOnRefreshListener(() -> {
            refreshData();
        });
        refreshData();
    }


    private void refreshData() {
        swipeRefresh.setRefreshing(true);

        getMyProfile();
        markAllWaitlist();
        loadWaitlist();
    }


    @Override
    protected void onResume() {
        super.onResume();

        refreshData();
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


    private void showWaitlistShimmer() {
        if (waitlistShimmer.getVisibility() != View.VISIBLE) {
            waitlistShimmer.setVisibility(View.VISIBLE);
            startShimmer(waitlistShimmer);
        }
    }

    private void hideWaitlistShimmer() {
        stopShimmer(waitlistShimmer);
        waitlistShimmer.setVisibility(View.GONE);
    }


    private void markAllWaitlist() {

        viewModel.markWaitlist().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    break;

                case SUCCESS:
                    Log.d("MARK_WAITLIST", "All waitlist marked as read");
                    break;

                case ERROR:
                    Log.e("MARK_WAITLIST", "Error: " + resource.message);
                    break;
            }
        });
    }

    private void loadWaitlist() {

        viewModel.getWaitlist().observe(this, resource -> {

            switch (resource.status) {

                case LOADING:

                    showWaitlistShimmer();

                    break;

                case SUCCESS:

                    hideWaitlistShimmer();
                    swipeRefresh.setRefreshing(false);
                    if (resource.data != null &&
                            resource.data.getWaitlist() != null) {

                        adapter = new WaitlistAdapter(
                                resource.data.getWaitlist()
                        );

                        recyclerView.setAdapter(adapter);

                        toggleEmptyState(resource.data.getWaitlist().isEmpty());

                        adapter.setOnCardClickListner(userId -> {

                            if ("offline".equalsIgnoreCase(myStatus)) {

                                Toast.makeText(
                                        this,
                                        "You are offline. Go online to notify waiters.",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                callWaitlistNotify(userId);
                            }
                        });
                    } else {
                        toggleEmptyState(true);
                    }

                    break;

                case ERROR:

                    hideWaitlistShimmer();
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

    private void toggleEmptyState(boolean isEmpty) {
        if (emptyState == null) return;
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }


    private void callWaitlistNotify(int userId) {

        viewModel.waitlistNotify(userId).observe(this, resource -> {

            switch (resource.status) {

                case LOADING:

                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (resource.data != null) {

                        Toast.makeText(
                                this,
                                resource.data.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();

                        if (adapter != null) {
                            adapter.removeItemByUserId(userId);
                            toggleEmptyState(adapter.getItemCount() == 0);
                        }
                    }

                    break;

                case ERROR:

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            resource.message,
                            Toast.LENGTH_SHORT
                    ).show();

                    break;
            }

        });
    }

    private void getMyProfile() {

        userLoginData user = SharedPref.getInstance(this).getUser();
        int myId = user.getId();

        viewModel.getProfile(myId).observe(this, resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS) {

                ProfileResponse response = resource.data;

                if (response != null && response.getUserProfile() != null) {

                    myStatus = response.getUserProfile().getStatus();

                    Log.d("PROFILE_STATUS", "Status: " + myStatus);
                }
            }
        });
    }

}
