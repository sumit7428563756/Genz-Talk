package com.genz.genztalks.helper;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.utils.ExoPlayerManager;
import com.github.chrisbanes.photoview.PhotoView;

public class FullScreenMediaActivity extends BaseActivity {

    private PlayerView playerView;
    private PhotoView fullImage;
    private ImageView backBtn;

    private ImageView btnMute;

    private ExoPlayer player;

    @OptIn(markerClass = UnstableApi.class)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_screen_media);
        setStatusBar(Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        playerView = findViewById(R.id.playerView);
        fullImage = findViewById(R.id.fullImage);
        backBtn = findViewById(R.id.backBtn);
        btnMute = findViewById(R.id.btnMute);
        fullImage.setMaximumScale(6f);
        fullImage.setMediumScale(3f);
        fullImage.setMinimumScale(1f);

        String mediaUrl = getIntent().getStringExtra("mediaUrl");
        boolean isVideo = getIntent().getBooleanExtra("isVideo", false);

        backBtn.setOnClickListener(v -> finish());

        if (isVideo) {
            showVideo(mediaUrl);
        } else {
            showImage(mediaUrl);
        }
    }

    private void showImage(String url) {

        playerView.setVisibility(View.GONE);
        fullImage.setVisibility(View.VISIBLE);
        btnMute.setVisibility(View.GONE);
        String finalUrl = resolveUrl(url);

        Glide.with(this)
                .load(finalUrl)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(fullImage);
    }

    private String resolveUrl(String url) {

        if (url == null) return null;

        // If already full URL → return
        if (url.startsWith("http") ||
                url.startsWith("content") ||
                url.startsWith("file")) {
            return url;
        }

        String base = ApiConstants.IMAGE_BASE_URL;

        // Ensure proper slash joining
        if (base.endsWith("/") && url.startsWith("/")) {
            return base + url.substring(1);
        } else if (!base.endsWith("/") && !url.startsWith("/")) {
            return base + "/" + url;
        } else {
            return base + url;
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void showVideo(String url) {

        fullImage.setVisibility(View.GONE);
        playerView.setVisibility(View.VISIBLE);
        btnMute.setVisibility(View.VISIBLE);
        String finalUrl = resolveUrl(url);

        Log.d("VIDEO_DEBUG", "Playing URL: " + finalUrl);

        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);


        player.setVolume(
                ExoPlayerManager.isMuted() ? 0f : 1f
        );

        btnMute.setImageResource(
                ExoPlayerManager.isMuted()
                        ? R.drawable.volume_mute
                        : R.drawable.volume
        );

        btnMute.setOnClickListener(v -> {

            ExoPlayerManager.toggleMute();

            boolean isMuted = ExoPlayerManager.isMuted();

            // Sync fullscreen player volume
            player.setVolume(isMuted ? 0f : 1f);

            btnMute.setImageResource(
                    isMuted
                            ? R.drawable.volume_mute
                            : R.drawable.volume
            );
        });

        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(finalUrl));
        player.setMediaItem(mediaItem);
        player.prepare();
        player.setPlayWhenReady(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }


    @Override
    protected void onPause() {
        super.onPause();

        if (player != null) {
            player.setPlayWhenReady(false);
            player.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

//        if (player != null) {
//            player.setPlayWhenReady(true);
//        }
    }
}
