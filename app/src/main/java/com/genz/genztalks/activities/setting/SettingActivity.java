package com.genz.genztalks.activities.setting;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.call.callHistoryActivity;
import com.genz.genztalks.activities.creator.creatorSplashActivity;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.membership.membershipActivity;
import com.genz.genztalks.activities.pages.pagesActivity;
import com.genz.genztalks.activities.support.gtSupportActivity;
import com.genz.genztalks.activities.waitlist.waitlistActivity;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.button.MaterialButton;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class   SettingActivity extends BaseActivity {

    private MainViewModel viewModel;
    private ImageView back;

   private MaterialButton waitlistCount, historyCount;

   private  int isFav = 0;


    private CardView support, membership, history,waitlist,contact,about,faq;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_settings);
        int bgColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(bgColor);
        getWindow().setNavigationBarColor(bgColor);

        back = findViewById(R.id.back);

        back.setOnClickListener(v -> onBackPressed());
        support = findViewById(R.id.support);
        membership = findViewById(R.id.membership);
        history = findViewById(R.id.callHistory);
        waitlist = findViewById(R.id.waitList);
        about = findViewById(R.id.aboutUs);
        contact = findViewById(R.id.contactUs);
        faq = findViewById(R.id.faq);
        waitlistCount = findViewById(R.id.waitlistCount);
        historyCount = findViewById(R.id.historyCount);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        history.setOnClickListener(v -> {
            startActivity(new Intent(SettingActivity.this, callHistoryActivity.class));
        });


        membership.setOnClickListener(v -> {
            startActivity(new Intent(SettingActivity.this, membershipActivity.class));
        });

        about.setOnClickListener(v -> {

            Intent intent = new Intent(this, pagesActivity.class);
            intent.putExtra("SLUG","about-us");
            startActivity(intent);

        });

        contact.setOnClickListener(v -> {

            Intent intent = new Intent(this, pagesActivity.class);
            intent.putExtra("SLUG","contact-us");
            startActivity(intent);

        });

        faq.setOnClickListener(v -> {

            Intent intent = new Intent(this, pagesActivity.class);
            intent.putExtra("SLUG","faq");
            startActivity(intent);

        });
       refreshData();
    }


    @Override
    protected void onResume() {
        super.onResume();

        refreshData();
    }


    private void refreshData() {
        viewModel.getUnreadCounts();
        getProfile();
    }

    private void observeUnreadCounts() {

        viewModel.getUnreadCounts().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    break;

                case SUCCESS:

                    int waitlistCountValue = 0;
                    int callCountValue = 0;

                    if (resource.data != null) {
                        waitlistCountValue = resource.data.getUnreadWaitlist();
                        callCountValue = resource.data.getUnreadMissedCalls();
                    }

                    if(isFav == 1) {

                        if (waitlistCountValue > 0) {
                            waitlistCount.setVisibility(View.VISIBLE);

                            if (waitlistCountValue > 99) {
                                waitlistCount.setText("99+");
                            } else {
                                waitlistCount.setText(String.valueOf(waitlistCountValue));
                            }

                        } else {
                            waitlistCount.setVisibility(View.GONE);
                        }

                    } else {
                        waitlistCount.setVisibility(View.GONE);
                    }

                    if (callCountValue > 0) {
                        historyCount.setVisibility(View.VISIBLE);

                        if (callCountValue > 99) {
                            historyCount.setText("99+");
                        } else {
                            historyCount.setText(String.valueOf(callCountValue));
                        }

                    } else {
                        historyCount.setVisibility(View.GONE);
                    }

                    break;

                case ERROR:
                    Log.e("UNREAD_DEBUG", "Error: " + resource.message);
                    break;
            }
        });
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

                        isFav = data.getIsFav();


                        if (data.getIsFav() == 1) {

                            support.setOnClickListener(v -> {
                                startActivity(new Intent(SettingActivity.this, gtSupportActivity.class));
                            });

                        } else {
                            support.setOnClickListener(v -> {
                                startActivity(new Intent(SettingActivity.this, creatorSplashActivity.class));
                            });

                        }


                        if (data.getIsFav() == 1) {

                            waitlist.setOnClickListener(v -> {
                                startActivity(new Intent(SettingActivity.this, waitlistActivity.class));
                            });

                        } else {
                            waitlist.setOnClickListener(v -> {
                                startActivity(new Intent(SettingActivity.this, creatorSplashActivity.class));
                            });

                        }
                    }
                    break;


                case ERROR:
                    Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


}
