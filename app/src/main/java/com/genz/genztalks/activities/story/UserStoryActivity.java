package com.genz.genztalks.activities.story;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.adapter.StoryPagerAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.StoriesData;
import com.genz.genztalks.model.response.GetStoriesResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.ExoPlayerManager;
import com.genz.genztalks.utils.MediaItem;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;



import dagger.hilt.android.AndroidEntryPoint;
import me.relex.circleindicator.CircleIndicator3;

@AndroidEntryPoint
public class UserStoryActivity extends BaseActivity {

    private ProgressBar progressBar;

    private ImageView back, pic,image;

    private CircleIndicator3 dotsIndicator;

    private ViewPager2 viewPager2;

    private final HashSet<Integer> viewedStoryIds = new HashSet<>();

    private List<StoriesData> storiesDataList = new ArrayList<>();

    private TextView name,date;

    private MaterialCardView viewer;

    private MainViewModel viewModel;


    private boolean isStoryPaused = false;

    private long storyDuration = 5000;

    private long remainingTime = storyDuration;

    private long timerStartTime = 0;

    private StoryPagerAdapter adapter;
    private int userId;

    private Runnable imageRunnable;
    private StoriesData storiesData;
    private final Handler handler = new Handler(Looper.getMainLooper());


    private List<MediaItem> mediaItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_view_userstory);
        setStatusBar(Color.BLACK);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }

        progressBar = findViewById(R.id.mystoryProgress);
        viewer = findViewById(R.id.viewerContainer);
        pic = findViewById(R.id.pic);
        viewPager2 = findViewById(R.id.storyViewPager);
        image = findViewById(R.id.Profile);
        name = findViewById(R.id.picName);
        date = findViewById(R.id.StoryDate);
        dotsIndicator = findViewById(R.id.dotsIndicator);

        viewer.setVisibility(View.GONE);
        pic.setVisibility(View.GONE);

        userId = getIntent().getIntExtra("USER_ID", -1);


        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                cancelImageTimer();
                ExoPlayerManager.release();

                viewStory();

                if (adapter == null) return;

                MediaItem item = adapter.getItem(position);

                progressBar.setVisibility(View.VISIBLE);

                if ("video".equalsIgnoreCase(item.getType())) {
                    viewPager2.post(() -> adapter.playVideoAt(position, viewPager2));
                } else {
                    progressBar.setVisibility(View.GONE);
                    startImageTimer();
                }
            }
        });


        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        getStories();
    }

    private void getStories() {


        viewModel.getStories().observe(this, storiesResource -> {
            if (storiesResource == null) return;

            switch (storiesResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    GetStoriesResponse response = storiesResource.data;
                    if (response == null || response.getStories() == null || response.getStories().isEmpty()) {
                        Toast.makeText(this, "No stories available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<StoriesData> filteredStories = new ArrayList<>();

                    for (StoriesData story : response.getStories()) {
                        if (story.getUserId() == userId) {
                            filteredStories.add(story);
                        }
                    }

                    if (filteredStories.isEmpty()) {
                        Toast.makeText(this, "No story found for this user", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    storiesDataList.clear();
                    storiesDataList.addAll(filteredStories);

                    StoriesData first = filteredStories.get(0);

                    loadAvatar(first.getAvatarUrl());
                    name.setText(first.getFullName());
                    date.setText(getTimeAgo(first.getCreatedAt()));

                    image.setOnClickListener(view -> {
                        Intent intent = new Intent(this, UserProfileActivity.class);
                        intent.putExtra("USER_ID", userId);
                        startActivity(intent);
                    });

                    setupViewPager(filteredStories);
                    break;
                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this,
                            storiesResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    public void viewStory() {

        if (storiesDataList == null || storiesDataList.isEmpty()) return;

        int position = viewPager2.getCurrentItem();
        if (position < 0 || position >= storiesDataList.size()) return;

        StoriesData currentStory = storiesDataList.get(position);

        if (viewedStoryIds.contains(currentStory.getId())) return;
        viewedStoryIds.add(currentStory.getId());

        viewModel.viewStory(currentStory.getId()).observe(this, storiesResource -> {
            if (storiesResource == null) return;

            switch (storiesResource.status) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, storiesResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    public void pauseImageStory() {

        if (isStoryPaused) return;

        handler.removeCallbacks(imageRunnable);

        long elapsed = System.currentTimeMillis() - timerStartTime;

        remainingTime = remainingTime - elapsed;

        if (remainingTime < 0) {
            remainingTime = 0;
        }

        isStoryPaused = true;
    }

    public void resumeImageStory() {

        if (!isStoryPaused) return;

        timerStartTime = System.currentTimeMillis();

        handler.postDelayed(imageRunnable, remainingTime);

        isStoryPaused = false;
    }


    public void toggleImageStory() {

        int position = viewPager2.getCurrentItem();

        if (adapter == null) return;

        MediaItem item = adapter.getItem(position);

        if (!"image".equalsIgnoreCase(item.getType())) {
            return;
        }

        if (isStoryPaused) {

            Toast.makeText(this, "Story resumed", Toast.LENGTH_SHORT).show();
            resumeImageStory();

        } else {

            Toast.makeText(this, "Story paused", Toast.LENGTH_SHORT).show();
            pauseImageStory();
        }
    }



    private void openCreateStory() {
        Intent intent = new Intent(this, CreateStoryActivity.class);
        startActivity(intent);
        finish();
    }

    private void finishWithResult() {
        Intent data = new Intent();
        data.putExtra("VIEWED_USER_ID", userId);
        setResult(Activity.RESULT_OK, data);
        finish();
    }



    private void setupViewPager(List<StoriesData> storiesList) {

        mediaItems.clear();

        for (StoriesData story : storiesList) {

            if (story.getMediaUrl() == null || story.getMediaUrl().isEmpty())
                continue;

            for (MediaData media : story.getMediaUrl()) {

                if (media.getUrl() == null || media.getUrl().isEmpty())
                    continue;

                String fullUrl = ApiConstants.IMAGE_BASE_URL + media.getUrl();

                mediaItems.add(new MediaItem(fullUrl, media.getType()));
            }
        }

        if (mediaItems.isEmpty()) return;

        adapter = new StoryPagerAdapter(mediaItems, progressBar, this::moveNextStory);

        viewPager2.setAdapter(adapter);
        viewPager2.setOnClickListener(null);
        viewPager2.setOffscreenPageLimit(1);

        setupDotsIndicator(mediaItems.size());

        viewPager2.post(() -> {
            MediaItem first = mediaItems.get(0);

            if ("video".equalsIgnoreCase(first.getType())) {
                adapter.playVideoAt(0, viewPager2);
            } else {
                startImageTimer();
            }
        });
    }


    private void setupDotsIndicator(int count) {

        if (count <= 1) {
            dotsIndicator.setVisibility(View.GONE);
        } else {
            dotsIndicator.setVisibility(View.VISIBLE);
            dotsIndicator.setViewPager(viewPager2);
        }
    }


    private void loadAvatar(String url) {

        url = ApiConstants.IMAGE_BASE_URL + url;

        progressBar.setVisibility(View.VISIBLE);

        Glide.with(this)
                .load(url)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .listener(new RequestListener<Drawable>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model,
                                                Target<Drawable> target, boolean isFirstResource) {
                        progressBar.setVisibility(View.GONE);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model,
                                                   Target<Drawable> target,
                                                   DataSource dataSource, boolean isFirstResource) {
                        progressBar.setVisibility(View.GONE);
                        return false;
                    }
                })
                .into(image);
    }

    private void moveNextStory() {
        if (adapter == null) return;

        int current = viewPager2.getCurrentItem();
        int total = adapter.getItemCount();

        if (current < total - 1) {
            viewPager2.setCurrentItem(current + 1, true);
        } else {
            finishWithResult();
        }
    }


    private void startImageTimer() {

        cancelImageTimer();

        timerStartTime = System.currentTimeMillis();

        imageRunnable = this::moveNextStory;

        handler.postDelayed(imageRunnable, remainingTime);

        isStoryPaused = false;
    }

    private void cancelImageTimer() {

        if (imageRunnable != null) {
            handler.removeCallbacks(imageRunnable);
        }

        remainingTime = storyDuration;
    }


    @Override
    protected void onPause() {
        super.onPause();
        cancelImageTimer();
        ExoPlayerManager.release();  // stop video
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelImageTimer();
        ExoPlayerManager.release();  // stop video
    }
}

