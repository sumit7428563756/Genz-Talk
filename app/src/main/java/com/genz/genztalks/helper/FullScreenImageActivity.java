package com.genz.genztalks.helper;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.genz.genztalks.R;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.github.chrisbanes.photoview.PhotoView;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class FullScreenImageActivity extends BaseActivity {

    private MainViewModel viewModel;
    private ProgressBar progressBar;
    private ImageView closeBtn;
    private PhotoView pic;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_fullscreen_image);
        setStatusBar(Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        pic = findViewById(R.id.fullImage);
        progressBar = findViewById(R.id.progressBar8);
        closeBtn = findViewById(R.id.closeBtn);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        userId = getIntent().getIntExtra("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "User id not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        closeBtn.bringToFront();
        closeBtn.setOnClickListener(v -> finish());

        pic.setOnClickListener(null);

        getUserProfile();
    }

    private void getUserProfile() {

        viewModel.getUserProfile(userId).removeObservers(this);

        viewModel.getUserProfile(userId).observe(this, profileResponseResource -> {
            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    ProfileResponse response = profileResponseResource.data;
                    if (response == null || response.getUserProfile() == null) return;

                    profileData profile = response.getUserProfile();

                    if (profile.getAvatarUrl() != null) {
                        loadAvatar(profile.getAvatarUrl());
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void loadAvatar(String url) {

        String fullUrl = ApiConstants.IMAGE_BASE_URL + url;

        progressBar.setVisibility(View.VISIBLE);

        Glide.with(this)
                .load(fullUrl)
                .error(R.drawable.logo) // optional
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e,
                                                Object model,
                                                Target<Drawable> target,
                                                boolean isFirstResource) {

                        progressBar.setVisibility(View.GONE);

                        Toast.makeText(
                                FullScreenImageActivity.this,
                                "Image load failed",
                                Toast.LENGTH_SHORT
                        ).show();

                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource,
                                                   Object model,
                                                   Target<Drawable> target,
                                                   DataSource dataSource,
                                                   boolean isFirstResource) {

                        progressBar.setVisibility(View.GONE);

                        // Enable zoom (PhotoView)
                        pic.setZoomable(true);

                        return false; // Glide sets image automatically
                    }
                })
                .into(pic);
    }
}
