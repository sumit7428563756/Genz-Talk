package com.genz.genztalks.activities.block;


import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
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

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.adapter.BlockedAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.blockedData;
import com.genz.genztalks.model.response.getBlockedResponse;
import com.genz.genztalks.network.MainViewModel;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class BlockedActivity extends BaseActivity {

     private RecyclerView blockedRecycler;
   private ProgressBar progressBar;

   private MainViewModel viewModel;
    private BlockedAdapter adapter;

    private ImageView back;

    private LinearLayout emptyState;

    private  View blockShimmer;

    List<blockedData> blockedList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blocked);

        int themeBg = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(themeBg);
        getWindow().setNavigationBarColor(themeBg);

         back = findViewById(R.id.back6);
        blockedRecycler = findViewById(R.id.blockedRecycler);
        progressBar = findViewById(R.id.Progressbar);
        blockShimmer = findViewById(R.id.blockShimmer);
        emptyState = findViewById(R.id.emptyState);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        adapter = new BlockedAdapter(this, blockedList, (data, position) -> {
            unblockUser(data.getId(), position);
        });



        blockedRecycler.setLayoutManager(new LinearLayoutManager(this));
        blockedRecycler.setAdapter(adapter);

        getBlockedUsers();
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


    private void showBlockShimmer() {
        if (blockShimmer.getVisibility() != View.VISIBLE) {
            blockShimmer.setVisibility(View.VISIBLE);
            startShimmer(blockShimmer);
        }
    }

    private void hideBlockShimmer() {
        stopShimmer(blockShimmer);
        blockShimmer.setVisibility(View.GONE);
    }

    private void getBlockedUsers() {
        showBlockShimmer();

        viewModel.getBlocked().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:
                   hideBlockShimmer();

                    getBlockedResponse response = resource.data;

                    List<blockedData> items =
                            (response != null) ? response.getBlockedData() : null;

                    if (items != null) {
                        adapter.updateList(items);
                    }
                    updateEmptyState();
                    break;

                case ERROR:

                    hideBlockShimmer();
                    updateEmptyState();
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
                  showBlockShimmer();
                    break;
            }
        });
    }


    private void unblockUser(int blockId, int position) {

        progressBar.setVisibility(View.VISIBLE);

        viewModel.Unblock(blockId).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this, "User Unblocked", Toast.LENGTH_SHORT).show();

                    blockedList.remove(position);
                    adapter.notifyItemRemoved(position);
                    adapter.notifyItemRangeChanged(position, blockedList.size());
                    updateEmptyState();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;
            }
        });
    }

    private void updateEmptyState() {
        boolean empty = blockedList == null || blockedList.isEmpty();
        if (emptyState != null) {
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        }
        if (blockedRecycler != null) {
            blockedRecycler.setVisibility(empty ? View.GONE : View.VISIBLE);
        }
    }

}
