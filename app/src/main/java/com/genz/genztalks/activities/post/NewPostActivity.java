package com.genz.genztalks.activities.post;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.adapter.NewPostAdapter;
import com.genz.genztalks.adapter.PostPreviewThumbAdapter;
import com.genz.genztalks.activities.post.CreatePostActivity;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.MediaItem;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class NewPostActivity extends BaseActivity {

    private RecyclerView recyclerView, thumbRecycler;
    private NewPostAdapter adapter;
    private PostPreviewThumbAdapter thumbAdapter;
    private EditText caption;
    private ProgressBar progressBar;
    private ImageView back;
    private MaterialButton shareButton;
//    private MaterialButton addMoreMedia;

    private TextView progress, nextAction;
    private FrameLayout loadingOverlay;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private ArrayList<MediaItem> mediaList = new ArrayList<>();
    private MainViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_new_post);
        setStatusBar(Color.TRANSPARENT);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(getResources().getColor(R.color.wallet_page_bg));
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }
        recyclerView = findViewById(R.id.newPostRecycler);
        thumbRecycler = findViewById(R.id.thumbRecycler);
        shareButton = findViewById(R.id.sharePost);
//        addMoreMedia = findViewById(R.id.addMoreMedia);
        nextAction = findViewById(R.id.nextAction);
        caption = findViewById(R.id.caption);
        back = findViewById(R.id.back9);
        progressBar = findViewById(R.id.postProgress);
        progress = findViewById(R.id.postUpload);
        loadingOverlay = findViewById(R.id.loadingOverlay);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        back.setOnClickListener(view -> onBackPressed());

        // Get media list from previous screen
        if (getIntent().getParcelableArrayListExtra("mediaList") != null) {
            mediaList = getIntent().getParcelableArrayListExtra("mediaList");
        }

        for (MediaItem item : mediaList) {
            Log.d("NewPost", "Received URI = " + item.getUri());
            Log.d("NewPost", "Received TYPE = " + item.getType());
        }

        adapter = new NewPostAdapter(this, mediaList, this::refreshAfterMediaChange);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerView.setAdapter(adapter);
        new PagerSnapHelper().attachToRecyclerView(recyclerView);

        thumbAdapter = new PostPreviewThumbAdapter(this, mediaList, position -> {
            recyclerView.smoothScrollToPosition(position);
            thumbAdapter.setSelectedPosition(position);
        });
        thumbRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        thumbRecycler.setAdapter(thumbAdapter);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                    if (lm == null) return;
                    int pos = lm.findFirstCompletelyVisibleItemPosition();
                    if (pos == RecyclerView.NO_POSITION) {
                        pos = lm.findFirstVisibleItemPosition();
                    }
                    if (pos >= 0 && pos < mediaList.size()) {
                        thumbAdapter.setSelectedPosition(pos);
                        thumbRecycler.smoothScrollToPosition(pos);
                    }
                }
            }
        });

        shareButton.setOnClickListener(v -> createPost());
        nextAction.setOnClickListener(v -> createPost());
//        addMoreMedia.setOnClickListener(v -> {
//            startActivity(new Intent(this, CreatePostActivity.class));
//            finish();
//        });
        refreshAfterMediaChange();
    }



    private void createPost() {

        shareButton.setEnabled(false);
        shareButton.setAlpha(0.6f);
        nextAction.setEnabled(false);
        nextAction.setAlpha(0.65f);

        String edCaption = caption.getText().toString().trim();

        ArrayList<File> filesToUpload = mediaItemsToFiles(mediaList);
        ArrayList<String> mediaTypes = new ArrayList<>();

        for (MediaItem item : mediaList) {
            mediaTypes.add(item.getType());
        }


        if (filesToUpload.isEmpty()) {
            Toast.makeText(this, "Please select media to upload", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.createPost(edCaption, mediaTypes, filesToUpload)
                .observe(this, resource -> {
                    if (resource == null) return;

                    switch (resource.status) {
                        case LOADING:
                            showLoadingOverlay();
                            break;

                        case SUCCESS:
                            progress.setText("Post uploaded successfully");
                            handler.postDelayed(() -> {
                                Intent intent = new Intent(NewPostActivity.this, HomeActivity2.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            }, 650);
                            break;


                        case ERROR:
                            hideLoadingOverlay();
                            shareButton.setEnabled(true);
                            shareButton.setAlpha(1f);
                            nextAction.setEnabled(true);
                            nextAction.setAlpha(1f);
                            Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                            break;
                    }
                });
    }

    private void refreshAfterMediaChange() {
        boolean hasMedia = !mediaList.isEmpty();
        shareButton.setEnabled(hasMedia);
        shareButton.setAlpha(hasMedia ? 1f : 0.5f);
        nextAction.setEnabled(hasMedia);
        nextAction.setAlpha(hasMedia ? 1f : 0.5f);
//        addMoreMedia.setVisibility(mediaList.size() >= 10 ? View.GONE : View.VISIBLE);
        if (thumbAdapter != null) {
            thumbAdapter.notifyDataSetChanged();
            if (hasMedia) {
                thumbAdapter.setSelectedPosition(0);
            }
        }
        if (!hasMedia) {
            Toast.makeText(this, "No media left. Add media to continue.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLoadingOverlay() {
        loadingOverlay.setAlpha(0f);
        loadingOverlay.setVisibility(View.VISIBLE);
        loadingOverlay.animate().alpha(1f).setDuration(180).start();
        progressBar.setVisibility(View.VISIBLE);
        progress.setVisibility(View.VISIBLE);
        progress.setText("Uploading your post...");
    }

    private void hideLoadingOverlay() {
        loadingOverlay.animate()
                .alpha(0f)
                .setDuration(150)
                .withEndAction(() -> {
                    loadingOverlay.setVisibility(View.GONE);
                    loadingOverlay.setAlpha(1f);
                    progressBar.setVisibility(View.GONE);
                    progress.setVisibility(View.VISIBLE);
                    progress.setText("Uploading your post...");
                })
                .start();
    }





    private ArrayList<File> mediaItemsToFiles(ArrayList<MediaItem> mediaItems) {
        ArrayList<File> files = new ArrayList<>();

        for (MediaItem item : mediaItems) {
            Uri uri = Uri.parse(item.getUri());

            Log.d("NewPost", "Converting URI = " + uri);
            Log.d("NewPost", "Media TYPE = " + item.getType());

            File file = uriToFile(uri, item.getType());
            if (file != null) {
                files.add(file);
                Log.d("NewPost", "File created = " + file.getAbsolutePath());
                Log.d("NewPost", "File size = " + file.length());
            }
        }
        return files;
    }




    private File uriToFile(Uri uri, String mediaType) {
        try {
            String extension;

            if (mediaType.startsWith("image")) {
                extension = ".jpg";
            } else if (mediaType.startsWith("video")) {
                extension = ".mp4";
            } else {
                Log.e("NewPost", "Unsupported media type: " + mediaType);
                return null;
            }

            File file = File.createTempFile(
                    "upload_" + System.currentTimeMillis(),
                    extension,
                    getCacheDir()
            );

            InputStream inputStream = getContentResolver().openInputStream(uri);
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[4096];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, len);
            }

            inputStream.close();
            outputStream.close();

            return file;

        } catch (Exception e) {
            Log.e("NewPost", "File conversion failed", e);
            return null;
        }
    }


}
