package com.genz.genztalks.activities.story;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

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
import com.genz.genztalks.helper.StoryViewersBottomSheet;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.StoriesData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.data.viewersData;
import com.genz.genztalks.model.response.GetStoriesResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.ExoPlayerManager;
import com.genz.genztalks.utils.MediaItem;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import dagger.hilt.android.AndroidEntryPoint;
import me.relex.circleindicator.CircleIndicator3;

@AndroidEntryPoint
public class MyStoryActivity extends BaseActivity {

    private ProgressBar progressBar;

    private ImageView back, pic, image,dots;

    private CircleIndicator3 dotsIndicator;

    private List<StoriesData> storiesDataList = new ArrayList<>();


    private ViewPager2 viewPager2;


    private boolean isStoryPaused = false;

    private long storyDuration = 5000;

    private long remainingTime = storyDuration;

    private long timerStartTime = 0;

    private TextView viewer, name, date,count;

    private MainViewModel viewModel;

    private StoriesData storiesData;

    private StoryPagerAdapter adapter;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable imageRunnable;

    private List<MediaItem> mediaItems = new ArrayList<>();

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_view_mystory);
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
        viewer = findViewById(R.id.Viewers);
        pic = findViewById(R.id.pic);
        viewPager2 = findViewById(R.id.storyViewPager);
        count = findViewById(R.id.count);
        dots = findViewById(R.id.dots);
        image = findViewById(R.id.Profile);
        name = findViewById(R.id.picName);
        date = findViewById(R.id.StoryDate);
        dotsIndicator = findViewById(R.id.dotsIndicator);
        View viewerContainer = findViewById(R.id.viewerContainer);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        dots.setOnClickListener(v -> showStoryOptionsBottomSheet());

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                cancelImageTimer();

                if (position >= 0 && position < storiesDataList.size()) {
                    StoriesData currentStory = storiesDataList.get(position);

                    // Call viewStory for this specific story
                    viewStory(currentStory.getId());

                    // Stop old video instantly
                    ExoPlayerManager.pause();

                    loadViewerCount(currentStory.getId());
                }

                if (adapter == null) return;
                if (position < 0 || position >= adapter.getItemCount()) return;

                MediaItem item = adapter.getItem(position);

                progressBar.setVisibility(View.VISIBLE);

                if ("video".equalsIgnoreCase(item.getType())) {
                    viewPager2.postDelayed(() -> {
                        if (viewPager2.getCurrentItem() != position) return;
                        adapter.playVideoAt(position, viewPager2);
                    }, 150);
                } else {
                    progressBar.setVisibility(View.GONE);
                    startImageTimer();
                }
            }
        });



        name.bringToFront();
        date.bringToFront();
        dots.bringToFront();

        viewerContainer.setOnClickListener(v -> getStoryViewers());

        getStories();
    }


    private void showStoryOptionsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_story_layout, null);
        dialog.setContentView(view);

        View clickDelete = view.findViewById(R.id.clickDelete);

        clickDelete.setOnClickListener(v -> {
            dialog.dismiss();
            deleteCurrentStory();
        });

        dialog.show();
    }



    private void getStories() {

        userLoginData user = SharedPref.getInstance(MyStoryActivity.this).getUser();
        int userId = user.getId();

        viewModel.getStories().observe(this, storiesResource -> {

            if (storiesResource == null) return;

            switch (storiesResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    GetStoriesResponse response = storiesResource.data;

                    if (response == null || response.getStories() == null) {
                        openCreateStory();
                        return;
                    }

                    List<StoriesData> myStories = new ArrayList<>();

                    for (StoriesData story : response.getStories()) {
                        if (story.getUserId() == userId) {
                            myStories.add(story);
                        }
                    }

                    if (myStories.isEmpty()) {
                        openCreateStory();
                        return;
                    }


                    storiesDataList.clear();
                    storiesDataList.addAll(myStories);

                    StoriesData first = myStories.get(0);

                    loadAvatar(first.getAvatarUrl());
                    name.setText(first.getFullName());
                    date.setText(getTimeAgo(first.getCreatedAt()));

                    image.setOnClickListener(view -> {
                        Intent intent = new Intent(this, UserProfileActivity.class);
                        intent.putExtra("USER_ID", first.getUserId());
                        startActivity(intent);
                    });


                    setupViewPager(myStories);
                    loadViewerCount(first.getId());

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, storiesResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    public void viewStory(int storyId) {
        viewModel.viewStory(storyId).observe(this, storiesResource -> {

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



    private void deleteCurrentStory() {
        int position = viewPager2.getCurrentItem();
        if (position < 0 || position >= storiesDataList.size()) return;

        StoriesData storyToDelete = storiesDataList.get(position);
        Integer storyId = storyToDelete.getId();

        if (storyId == null) {
            Toast.makeText(this, "Invalid story", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        viewModel.deleteStory(storyId).observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    if (resource.data != null && resource.data.getMessage() != null) {
                        Toast.makeText(this, resource.data.getMessage(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Story deleted", Toast.LENGTH_SHORT).show();
                    }

                    // Remove story from list & adapter
                    storiesDataList.remove(position);
                    adapter.removeItem(position);

                    // Move to next story or finish
                    if (!storiesDataList.isEmpty()) {
                        int nextPos = Math.min(position, storiesDataList.size() - 1);
                        viewPager2.setCurrentItem(nextPos, true);
                    } else {
                        finish();
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message != null ? resource.message : "Failed to delete story", Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void loadViewerCount(int storyId) {

        viewModel.StoryViewers(storyId).observe(this, resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {

                int totalCount = 0;
//
//                if (resource.data.getCount() != null) {
//                    totalCount = resource.data.getCount();
//                }

                if (resource.data.getCount() != null) {

                    totalCount = Math.max(
                            resource.data.getCount() - 1,
                            0
                    );
                }

                count.setText(String.valueOf(totalCount));
            }
        });
    }




    //get Story Viewers
    private void getStoryViewers() {

        if (storiesDataList == null || storiesDataList.isEmpty()) {
            Toast.makeText(this, "No story found", Toast.LENGTH_SHORT).show();
            return;
        }

        int position = viewPager2.getCurrentItem();

        if (position < 0 || position >= storiesDataList.size()) {
            Toast.makeText(this, "Invalid story", Toast.LENGTH_SHORT).show();
            return;
        }

        StoriesData currentStory = storiesDataList.get(position);

        progressBar.setVisibility(View.VISIBLE);

        viewModel.StoryViewers(currentStory.getId()).observe(this, storiesResource -> {

            if (storiesResource == null) return;

            switch (storiesResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    List<viewersData> viewersList = new ArrayList<>();

                    if (storiesResource.data != null && storiesResource.data.getViewers() != null) {
//                        viewersList = storiesResource.data.getViewers();

                        viewersList = new ArrayList<>();

                        int myId = SharedPref.getInstance(this)
                                .getUser()
                                .getId();

                        for (viewersData viewer : storiesResource.data.getViewers()) {

                            if (viewer.getId() != myId) {
                                viewersList.add(viewer);
                            }
                        }
                    }

                    int totalCount = 0;
                    if (storiesResource.data != null &&
                            storiesResource.data.getCount() != null) {

                        totalCount = Math.max(
                                storiesResource.data.getCount() - 1,
                                0
                        );
                    }

                    count.setText(String.valueOf(totalCount));

                    StoryViewersBottomSheet sheet =
                            StoryViewersBottomSheet.newInstance(new ArrayList<>(viewersList));
                    sheet.show(getSupportFragmentManager(), "StoryViewersSheet");

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, storiesResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void openCreateStory() {
        Intent intent = new Intent(this, CreateStoryActivity.class);
        startActivity(intent);
        finish();
    }


    private void setupViewPager(List<StoriesData> storiesList) {

        mediaItems.clear();

        for (StoriesData story : storiesList) {

            List<MediaData> mediaList = story.getMediaUrl();

            if (mediaList == null || mediaList.isEmpty())
                continue;

            for (MediaData media : mediaList) {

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

    private void setupDotsIndicator(int count) {

        if (count <= 1) {
            dotsIndicator.setVisibility(View.GONE);
        } else {
            dotsIndicator.setVisibility(View.VISIBLE);
            dotsIndicator.setViewPager(viewPager2);
        }
    }


    public static String getTimeAgo(String createdAt) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date pastDate = sdf.parse(createdAt);
            Date now = new Date();

            long seconds = (now.getTime() - pastDate.getTime()) / 1000;

            if (seconds < 60) {
                return "Just now";
            }

            long minutes = seconds / 60;
            if (minutes < 60) {
                return minutes + " minutes ago";
            }

            long hours = minutes / 60;
            if (hours < 24) {
                return hours + " hours ago";
            }

            long days = hours / 24;
            if (days < 7) {
                return days + " days ago";
            }

            long weeks = days / 7;
            if (weeks < 4) {
                return weeks + " weeks ago";
            }

            long months = days / 30;
            if (months < 12) {
                return months + " months ago";
            }

            long years = days / 365;
            return years + " years ago";

        } catch (Exception e) {
            e.printStackTrace();
            return createdAt;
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
            finish();
        }
    }


    private void startImageTimer() {

        cancelImageTimer();

        timerStartTime = System.currentTimeMillis();

        imageRunnable = this::moveNextStory;

        handler.postDelayed(imageRunnable, remainingTime);

        isStoryPaused = false;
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
        ExoPlayerManager.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelImageTimer();
        ExoPlayerManager.release();
    }
}
