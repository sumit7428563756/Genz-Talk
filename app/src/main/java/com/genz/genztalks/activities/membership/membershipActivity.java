package com.genz.genztalks.activities.membership;

import android.content.Intent;
import android.graphics.Color;
import android.media.Image;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.support.myTicketActivity;
import com.genz.genztalks.adapter.MembershipAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.MembershipData;
import com.genz.genztalks.model.data.myMembershipData;
import com.genz.genztalks.model.response.membershipStatusResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class membershipActivity extends BaseActivity {
    private MainViewModel viewModel;
    private RecyclerView recyclerView;

    private ProgressBar progressBar;

    private boolean isMembershipActive = false;

    private ImageView back;
    private MembershipAdapter adapter;
    private List<MembershipData> list = new ArrayList<>();

    private TextView membership;

    private int activeBundleId = -1;

    private String membershipExpiryDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_membership);
        int bgColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(bgColor);
        getWindow().setNavigationBarColor(bgColor);

        back = findViewById(R.id.postBack);
        membership = findViewById(R.id.membership);
        progressBar = findViewById(R.id.mypostProgress);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        recyclerView = findViewById(R.id.postRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        membership.setOnClickListener(view -> {
            startActivity(new Intent(this, myMembershipActivity.class));
        });

        adapter = new MembershipAdapter(this, list, activeBundleId, item -> {

            if (isMembershipActive) {
                showMembershipDialog(membershipExpiryDate);
                return;
            }

            buyMembership(item.getId());

        });
        recyclerView.setAdapter(adapter);

        loadMembership();
        checkMembershipStatus();

    }


    private void loadMembership() {

        viewModel.getMembership().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    if (resource.data != null) {

                        list.clear();
                        list.addAll(resource.data.getPlans());

                        adapter.notifyDataSetChanged();
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void buyMembership(int bundleId) {

        viewModel.buyMembership(bundleId).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (resource.data != null) {

                        Toast.makeText(this,
                                resource.data.getMessage(),
                                Toast.LENGTH_SHORT).show();

                        checkMembershipStatus();
                    }

                    break;

                case ERROR:

                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this,
                            resource.message,
                            Toast.LENGTH_SHORT).show();

                    break;
            }
        });
    }


    private void checkMembershipStatus() {

        viewModel.membershipStatus().observe(this, resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {

                membershipStatusResponse.Application app =
                        resource.data.getApplication();

                if (app != null && app.getIsFav() == 1 && !app.isExpired()) {

                    isMembershipActive = true;

                    membershipExpiryDate = app.getFavExpiry();

                    showMembershipDialog(app.getFavExpiry());
                }
            }
        });
    }

    private void showMembershipDialog(String expiryDate) {

        View view = getLayoutInflater()
                .inflate(R.layout.dialog_membership_status, null);

        TextView txtExpiry = view.findViewById(R.id.txtExpiry);
        MaterialButton btnOk = view.findViewById(R.id.btnOk);

        txtExpiry.setText("Your membership expires on\n" + expiryDate);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(true)
                .create();

        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        btnOk.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }



}
