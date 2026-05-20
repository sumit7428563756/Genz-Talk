package com.genz.genztalks.utils;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.OptIn;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.SimpleCache;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;

public class ExoPlayerManager {

    private static ExoPlayer player;
    private static PlayerView currentPlayerView;
    private static Player.Listener listener;

    private static boolean isMuted = false;

    @OptIn(markerClass = UnstableApi.class)
    public static ExoPlayer getPlayer(Context context) {
        if (player == null) {

            SimpleCache cache = VideoCache.getInstance(context);

            DataSource.Factory upstreamFactory =
                    new DefaultDataSource.Factory(context);

            CacheDataSource.Factory cacheDataSourceFactory =
                    new CacheDataSource.Factory()
                            .setCache(cache)
                            .setUpstreamDataSourceFactory(upstreamFactory)
                            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);


            DefaultMediaSourceFactory mediaSourceFactory =
                    new DefaultMediaSourceFactory(cacheDataSourceFactory);

            player = new ExoPlayer.Builder(context.getApplicationContext())
                    .setMediaSourceFactory(mediaSourceFactory)
                    .build();
            player.setRepeatMode(Player.REPEAT_MODE_OFF);

            player.setVolume(isMuted ? 0f : 1f);
        }
        return player;
    }

    public static void playVideo(Context context,
                                 PlayerView playerView,
                                 String url,
                                 Runnable onReady,
                                 Runnable onVideoEnd) {

        ExoPlayer exoPlayer = getPlayer(context);

        if (currentPlayerView != null && currentPlayerView != playerView) {
            currentPlayerView.setPlayer(null);
        }

        currentPlayerView = playerView;

        playerView.setPlayer(exoPlayer);
        playerView.setUseController(false);


        exoPlayer.setVolume(isMuted ? 0f : 1f);

        if (listener != null) {
            exoPlayer.removeListener(listener);
        }

        listener = new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {

                if (state == Player.STATE_READY) {
                    if (onReady != null) onReady.run();
                }

                if (state == Player.STATE_ENDED) {
                    if (onVideoEnd != null) onVideoEnd.run();
                }
            }
        };

        exoPlayer.addListener(listener);

        exoPlayer.stop();
        exoPlayer.clearMediaItems();

        MediaItem item = new MediaItem.Builder()
                .setUri(Uri.parse(url))
                .build();
        exoPlayer.setMediaItem(item);

        exoPlayer.prepare();
        exoPlayer.play();
    }

    public static void attachPlayer(PlayerView playerView) {
        if (player != null) {
            if (currentPlayerView != null && currentPlayerView != playerView) {
                currentPlayerView.setPlayer(null);
            }
            currentPlayerView = playerView;
            playerView.setPlayer(player);
        }
    }

    public static void toggleMute() {

        if (player == null) return;

        isMuted = !isMuted;

        player.setVolume(isMuted ? 0f : 1f);
    }

    // Set mute directly
    public static void setMuted(boolean muted) {

        isMuted = muted;

        if (player != null) {
            player.setVolume(isMuted ? 0f : 1f);
        }
    }

    // Get mute state
    public static boolean isMuted() {
        return isMuted;
    }


    public static void pause() {
        if (player != null) {
            player.pause();
        }
    }

    public static void stop() {
        if (player != null) {
            player.stop();
        }
    }

    public static void release() {
        if (player != null) {
            player.release();
            player = null;
        }

        currentPlayerView = null;
        listener = null;
    }
}
