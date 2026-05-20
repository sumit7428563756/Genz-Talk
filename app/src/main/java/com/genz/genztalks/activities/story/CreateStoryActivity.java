package com.genz.genztalks.activities.story;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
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
public class CreateStoryActivity extends BaseActivity {

    private static final int PICK_MEDIA = 101;
    private static final int MAX_MEDIA = 1;

    private ImageView back, image;

    private TextView upload;

    private MaterialButton share;
    private ProgressBar progressBar;

    private VideoView video;

    private MainViewModel viewModel;

    private ArrayList<MediaItem> mediaList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_create_story);
        setStatusBar(Color.BLACK);

//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }

        back = findViewById(R.id.storyBack);
        share = findViewById(R.id.AddStory);
        image = findViewById(R.id.storyImage);
        video = findViewById(R.id.videoView);
        progressBar = findViewById(R.id.storyProgress);
        upload = findViewById(R.id.uploadText);


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        openMediaPicker();

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);



        updateButtonState();

        share.setOnClickListener(v -> {
            if (mediaList.isEmpty()) {
                openMediaPicker();
            } else {
                uploadStory();
            }
        });
    }


    private void updateButtonState() {
        if (mediaList.isEmpty()) {
            share.setText("Select Image/Video");
        } else {
            share.setText("Add Story");
        }
    }



    private void openMediaPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false);
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"});
        startActivityForResult(intent, PICK_MEDIA);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_MEDIA) {

            // If user pressed back without selecting
            if (resultCode != RESULT_OK || data == null) {
                Toast.makeText(this, "No media selected", Toast.LENGTH_SHORT).show();
                updateButtonState();
                return;
            }

            if (data.getData() != null) {
                mediaList.clear(); // only 1 allowed
                handleMediaUri(data.getData());
            }

            updateButtonState();
        }
    }

    private void handleMediaUri(Uri uri) {
        String type = getContentResolver().getType(uri);

        if (type != null && (type.startsWith("image") || type.startsWith("video"))) {

            String mediaType = type.startsWith("image") ? "image" : "video";

            mediaList.add(new MediaItem(uri.toString(), mediaType));

            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (type.startsWith("image")) {
                video.setVisibility(View.GONE);
                image.setVisibility(View.VISIBLE);

                try {
                    InputStream inputStream = getContentResolver().openInputStream(uri);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                    image.setImageBitmap(bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                }

            } else if (type.startsWith("video")) {
                image.setVisibility(View.GONE);
                video.setVisibility(View.VISIBLE);

                video.setVideoURI(uri);
                video.setOnPreparedListener(mp -> {
                    mp.setLooping(true);
                    video.start();
                });

                MediaController mediaController = new MediaController(this);
                mediaController.setAnchorView(video);
                video.setMediaController(mediaController);
            }
        }
    }



    private void uploadStory() {

        if (mediaList.isEmpty()) {
            Toast.makeText(this, "No media selected", Toast.LENGTH_SHORT).show();
            return;
        }

        share.setEnabled(false);
        share.setAlpha(0.6f);


        MediaItem mediaItem = mediaList.get(0);
        Uri uri = Uri.parse(mediaItem.getUri());
        String type = mediaItem.getType();

        File mediaFile = uriToFile(uri, type);

        if (mediaFile == null) {
            Toast.makeText(this, "Failed to prepare media", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("CreateStoryActivity", "Uploading media URI: " + uri + ", type: " + type);

        viewModel.createStory(type, mediaFile)
                .observe(this, resource -> {
                    switch (resource.status) {
                        case LOADING:
                            progressBar.setVisibility(View.VISIBLE);
                            upload.setVisibility(View.VISIBLE);
                            break;
                        case SUCCESS:
                            progressBar.setVisibility(View.GONE);
                            upload.setVisibility(View.GONE);
                            Toast.makeText(this, "Story uploaded successfully", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, MyStoryActivity.class));
                            finish();
                            break;
                        case ERROR:
                            progressBar.setVisibility(View.GONE);
                            upload.setVisibility(View.GONE);
                            Toast.makeText(this, "Failed to upload", Toast.LENGTH_SHORT).show();
                            break;
                    }
                });
    }

    private File uriToFile(Uri uri, String type) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            String fileName = "media";

            if (type.startsWith("image")) fileName += ".jpg";
            else if (type.startsWith("video")) fileName += ".mp4";

            File file = new File(getCacheDir(), fileName);
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, read);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();

            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
