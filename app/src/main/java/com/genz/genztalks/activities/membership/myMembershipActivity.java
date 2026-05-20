    package com.genz.genztalks.activities.membership;

    import android.content.Intent;
    import android.graphics.Color;
    import android.media.Image;
    import android.os.Bundle;
    import android.os.Handler;
    import android.util.Log;
    import android.view.View;
    import android.widget.FrameLayout;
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
    import androidx.lifecycle.LiveData;
    import androidx.lifecycle.Observer;
    import androidx.lifecycle.ViewModelProvider;
    import androidx.recyclerview.widget.LinearLayoutManager;
    import androidx.recyclerview.widget.RecyclerView;

    import com.genz.genztalks.R;
    import com.genz.genztalks.activities.creator.GtCreatorActivity;
    import com.genz.genztalks.activities.creator.creatorSplashActivity;
    import com.genz.genztalks.activities.creator.creatorStatus;
    import com.genz.genztalks.activities.setting.SettingActivity;
    import com.genz.genztalks.activities.support.gtSupportActivity;
    import com.genz.genztalks.activities.transaction.walletActivity;
    import com.genz.genztalks.activities.waitlist.waitlistActivity;
    import com.genz.genztalks.adapter.MembershipAdapter;
    import com.genz.genztalks.adapter.myMembershipAdapter;
    import com.genz.genztalks.helper.BaseActivity;
    import com.genz.genztalks.model.data.MembershipData;
    import com.genz.genztalks.model.data.myMembershipData;
    import com.genz.genztalks.model.data.profileData;
    import com.genz.genztalks.model.data.userLoginData;
    import com.genz.genztalks.model.response.ProfileResponse;
    import com.genz.genztalks.model.response.membershipStatusResponse;
    import com.genz.genztalks.model.response.myMembershipResponse;
    import com.genz.genztalks.model.response.pauseMembershipResponse;
    import com.genz.genztalks.model.response.resumeMembershipResponse;
    import com.genz.genztalks.network.MainViewModel;
    import com.genz.genztalks.network.Resource;
    import com.genz.genztalks.utils.SharedPref;
    import com.google.android.material.bottomsheet.BottomSheetDialog;
    import com.google.android.material.button.MaterialButton;

    import java.util.ArrayList;
    import java.util.List;

    import dagger.hilt.android.AndroidEntryPoint;

    @AndroidEntryPoint
    public class myMembershipActivity extends BaseActivity {
        private MainViewModel viewModel;
        private RecyclerView recyclerView;

        private ProgressBar progressBar;

        private int isPrivate = 0;

        private boolean isMembershipActive = false;

        private ImageView back;

        private int isPaused = 0;

        private int isActive = 0;

        private String status = "none";

        private ImageView dots;
        private myMembershipAdapter adapter;
        private List<myMembershipData> list = new ArrayList<>();


        private String membershipStatus = "";

        private String membershipExpiryDate = "";

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_my_membership);
            back = findViewById(R.id.postBack);
            progressBar = findViewById(R.id.SaveProgress);
            dots = findViewById(R.id.dots);
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onBackPressed();
                }
            });

            dots.setOnClickListener(v -> showBottomSheet());

            viewModel = new ViewModelProvider(this).get(MainViewModel.class);

            recyclerView = findViewById(R.id.saveRecycler);
            recyclerView.setLayoutManager(new LinearLayoutManager(this));

            adapter = new myMembershipAdapter(this, list, bundleId -> {
                checkAndBuyMembership(bundleId);
            });
            recyclerView.setAdapter(adapter);

            getProfile();

            loadMyMembership();

        }

        private void checkAndBuyMembership(int bundleId) {

            observeResourceOnce(viewModel.membershipStatus(), resource -> {

                if (resource == null) return;

                if (resource.status == Resource.Status.LOADING) {
                    progressBar.setVisibility(View.VISIBLE);
                    return;
                }

                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {

                    progressBar.setVisibility(View.GONE);

                    membershipStatusResponse.Application app =
                            resource.data.getApplication();

                    if (app != null && app.getIsFav() == 1 && !app.isExpired()) {

                        String expiry = app.getFavExpiry();
                        showMembershipDialog(expiry);

                    } else {
                        buyMembership(bundleId);
                    }
                }

                if (resource.status == Resource.Status.ERROR) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                }
            });
        }


        private void buyMembership(int bundleId) {


            observeResourceOnce( viewModel.buyMembership(bundleId), resource -> {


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


        public void showBottomSheet() {

            BottomSheetDialog dialog = new BottomSheetDialog(this);
            View view = getLayoutInflater().inflate(R.layout.bottom_sheet_layout8, null);
            dialog.setContentView(view);


            TextView textStop = view.findViewById(R.id.txtStop);
            TextView textResume = view.findViewById(R.id.textResume);
            ImageView iconStop = view.findViewById(R.id.stopMembership);
            ImageView iconResume = view.findViewById(R.id.resumeMembership);

            View stop = view.findViewById(R.id.stop);
            View resume = view.findViewById(R.id.resume);


            if (isActive == 1) {
                textResume.setVisibility(View.GONE);
                iconResume.setVisibility(View.GONE);
                resume.setVisibility(View.GONE);

                textStop.setVisibility(View.VISIBLE);
                iconStop.setVisibility(View.VISIBLE);
                stop.setVisibility(View.VISIBLE);

            } else {
                textStop.setVisibility(View.GONE);
                iconStop.setVisibility(View.GONE);
                stop.setVisibility(View.GONE);

                textResume.setVisibility(View.VISIBLE);
                iconResume.setVisibility(View.VISIBLE);
                resume.setVisibility(View.VISIBLE);
            }

            stop.setOnClickListener(v -> {
                dialog.dismiss();
                if (isActive == 1) {
                    showPauseDialog();
                }
            });

            resume.setOnClickListener(v -> {
                dialog.dismiss();
                if (isActive == 0) {
                    showResumeDialog();
                }
            });

            dialog.show();
        }


        private void showPauseDialog() {

            View view = getLayoutInflater().inflate(R.layout.stop_membership_dialog, null);

            ImageView cross = view.findViewById(R.id.cross);
            MaterialButton cancel = view.findViewById(R.id.cancelbtn);
            MaterialButton stopBtn = view.findViewById(R.id.Stopbtn);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(view)
                    .setCancelable(true)
                    .create();

            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            cross.setOnClickListener(v -> dialog.dismiss());
            cancel.setOnClickListener(v -> dialog.dismiss());

            stopBtn.setOnClickListener(v -> {
                dialog.dismiss();
                pauseMembershipApi();
            });

            dialog.show();
        }


        private void showResumeDialog() {

            View view = getLayoutInflater().inflate(R.layout.resume_membership_dialog, null);

            ImageView cross = view.findViewById(R.id.cross);
            MaterialButton cancel = view.findViewById(R.id.cancelbtn);
            MaterialButton resumeBtn = view.findViewById(R.id.Stopbtn);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(view)
                    .setCancelable(true)
                    .create();

            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            cross.setOnClickListener(v -> dialog.dismiss());
            cancel.setOnClickListener(v -> dialog.dismiss());

            resumeBtn.setOnClickListener(v -> {
                dialog.dismiss();

                if (isPrivate == 1) {

                    Toast.makeText(this,
                            "Please make your account public ",
                            Toast.LENGTH_SHORT).show();

                } else {
                    resumeMembershipApi();
                }
            });

            dialog.show();
        }


        private void resumeMembershipApi() {

            LiveData<Resource<resumeMembershipResponse>> liveData =
                    viewModel.resumeMembership();

            observeResourceOnce(liveData, resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case LOADING:
                        progressBar.setVisibility(View.VISIBLE);
                        break;

                    case SUCCESS:
                        progressBar.setVisibility(View.GONE);

                        if (resource.data != null && resource.data.isSuccess()) {

                            Log.d("RESUME_DEBUG", "SUCCESS CALLED");

                            Toast.makeText(this,
                                    "Membership Resumed",
                                    Toast.LENGTH_SHORT).show();


                            isActive = 1;
                            isPaused = 0;


                            loadMyMembership();

                        } else {
                            Toast.makeText(this,
                                    "Resume failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                        break;

                    case ERROR:
                        progressBar.setVisibility(View.GONE);

                        Log.e("RESUME_ERROR", "Error: " + resource.message);

                        Toast.makeText(this,
                                resource.message != null ? resource.message : "Something went wrong",
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });
        }




        private void pauseMembershipApi() {

            observeResourceOnce(viewModel.pauseMembership(), resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case LOADING:
                        progressBar.setVisibility(View.VISIBLE);
                        break;

                    case SUCCESS:
                        progressBar.setVisibility(View.GONE);

                        Toast.makeText(this, "Membership Paused", Toast.LENGTH_SHORT).show();

                        isActive = 0;

                        loadMyMembership();

                        break;

                    case ERROR:
                        progressBar.setVisibility(View.GONE);
    //                    if (resource.message != null && !resource.message.isEmpty()) {
    //                        Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
    //                    }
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


        private void getProfile() {
            userLoginData user = SharedPref.getInstance(this).getUser();
            int userId = user.getId();
            viewModel.getProfile(userId).observe(this, profileResponseResource -> {
                if (profileResponseResource == null) return;

                switch (profileResponseResource.status) {

                    case LOADING:
                        break;

                    case SUCCESS:
                        ProfileResponse response = profileResponseResource.data;

                        if (response != null && response.getUserProfile() != null) {

                            profileData data = response.getUserProfile();

                            isPrivate = data.getIsPrivate();


                        }
                        break;


                    case ERROR:
                        Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                        break;
                }
            });
        }



        LiveData<Resource<myMembershipResponse>> membershipLiveData;

        private void loadMyMembership() {

            progressBar.setVisibility(View.VISIBLE);

            viewModel.getMyMembership().observe(this, resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case SUCCESS:

                        progressBar.setVisibility(View.GONE);

                        list.clear();

                        if (resource.data != null && resource.data.getMembership() != null) {
                            list.add(resource.data.getMembership());
                        }

                        String status = resource.data != null ? resource.data.getStatus() : "";

                        if ("none".equalsIgnoreCase(status)) {
                            dots.setVisibility(View.GONE);
                        } else {
                            dots.setVisibility(View.VISIBLE);
                        }

                        if ("active".equalsIgnoreCase(status)) {
                            isActive = 1;
                            isPaused = 0;
                        } else if ("paused".equalsIgnoreCase(status)) {
                            isActive = 0;
                            isPaused = 1;
                        } else {
                            isActive = 0;
                            isPaused = 0;
                        }

                        adapter.notifyDataSetChanged();
                        break;

                    case ERROR:
                        progressBar.setVisibility(View.GONE);

                        Toast.makeText(this,
                                resource.message != null ? resource.message : "Failed to load",
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });
        }

        private <T> void observeResourceOnce(LiveData<Resource<T>> liveData,
                                             Observer<Resource<T>> observer) {

            liveData.observe(this, new Observer<Resource<T>>() {

                @Override
                public void onChanged(Resource<T> resource) {

                    if (resource == null) return;

                    observer.onChanged(resource);


                    if (resource.status == Resource.Status.SUCCESS) {
                        liveData.removeObserver(this);
                    }
                }
            });
        }


    }
