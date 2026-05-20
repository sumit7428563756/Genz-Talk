package com.genz.genztalks.adapter;

import android.annotation.SuppressLint;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.story.MyStoryActivity;
import com.genz.genztalks.activities.story.UserStoryActivity;
import com.genz.genztalks.utils.ExoPlayerManager;
import com.genz.genztalks.utils.MediaItem;
import com.github.chrisbanes.photoview.PhotoView;

import java.util.List;

public class StoryPagerAdapter extends RecyclerView.Adapter<StoryPagerAdapter.StoryVH> {

    private final List<MediaItem> list;
    private final ProgressBar progressBar;
    private final Runnable onVideoEnd;

    private int currentPlayingPosition = -1;

    public void removeItem(int position) {
        if (position < 0 || position >= list.size()) return;

        list.remove(position);

        // If the removed item is the currently playing video, stop it
        if (position == currentPlayingPosition) {
            stopVideo();
        }

        notifyItemRemoved(position);
    }


    public StoryPagerAdapter(List<MediaItem> list, ProgressBar progressBar, Runnable onVideoEnd) {
        this.list = list;
        this.progressBar = progressBar;
        this.onVideoEnd = onVideoEnd;
    }
    public MediaItem getItem(int position) {
        return list.get(position);
    }


    @NonNull
    @Override
    public StoryVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saw_mystory, parent, false);
        return new StoryVH(view);
    }

    @OptIn(markerClass = UnstableApi.class)
    @Override
    public void onBindViewHolder(@NonNull StoryVH holder, @SuppressLint("RecyclerView") int position) {

        MediaItem item = list.get(position);

        holder.storyImage.setVisibility(View.VISIBLE);
        holder.playerView.setVisibility(View.GONE);
        holder.storyImage.setImageDrawable(null);

        if ("image".equalsIgnoreCase(item.getType())) {

            holder.storyImage.setZoomable(true);

            holder.storyImage.setMaximumScale(5f);
            holder.storyImage.setMediumScale(2f);
            holder.storyImage.setMinimumScale(1f);

            holder.storyImage.setOnPhotoTapListener((view, x, y) -> {

                if (holder.storyImage.getContext() instanceof MyStoryActivity) {

                    MyStoryActivity activity =
                            (MyStoryActivity) holder.storyImage.getContext();

                    activity.toggleImageStory();

                } else if (holder.storyImage.getContext() instanceof UserStoryActivity) {

                    UserStoryActivity activity =
                            (UserStoryActivity) holder.storyImage.getContext();

                    activity.toggleImageStory();
                }
            });


            // Prevent ViewPager swipe while zooming
            holder.storyImage.setOnMatrixChangeListener(rect -> {

                boolean zoomed = holder.storyImage.getScale() > 1f;

                ViewPager2 vp = (ViewPager2) holder.itemView.getParent().getParent();

                if (vp != null) {
                    vp.setUserInputEnabled(!zoomed);
                }

                if (holder.storyImage.getContext() instanceof MyStoryActivity) {

                    MyStoryActivity activity =
                            (MyStoryActivity) holder.storyImage.getContext();

                    if (zoomed) {
                        activity.pauseImageStory();
                    } else {
                        activity.resumeImageStory();
                    }

                } else if (holder.storyImage.getContext() instanceof UserStoryActivity) {

                    UserStoryActivity activity =
                            (UserStoryActivity) holder.storyImage.getContext();

                    if (zoomed) {
                        activity.pauseImageStory();
                    } else {
                        activity.resumeImageStory();
                    }
                }
            });

            if (progressBar != null)
                progressBar.setVisibility(View.VISIBLE);

            Glide.with(holder.storyImage.getContext())
                    .load(item.getUri())
                    .listener(new RequestListener<Drawable>() {

                        @Override
                        public boolean onLoadFailed(
                                GlideException e,
                                Object model,
                                Target<Drawable> target,
                                boolean isFirstResource
                        ) {

                            if (progressBar != null)
                                progressBar.setVisibility(View.GONE);

                            return false;
                        }

                        @Override
                        public boolean onResourceReady(
                                Drawable resource,
                                Object model,
                                Target<Drawable> target,
                                com.bumptech.glide.load.DataSource dataSource,
                                boolean isFirstResource
                        ) {

                            if (progressBar != null)
                                progressBar.setVisibility(View.GONE);

                            return false;
                        }
                    })
                    .into(holder.storyImage);
        } else if ("video".equalsIgnoreCase(item.getType())) {

            holder.btnMute.setVisibility(View.VISIBLE);

            holder.btnMute.setImageResource(
                    ExoPlayerManager.isMuted()
                            ? R.drawable.volume_mute
                            : R.drawable.volume
            );

            holder.btnMute.setOnClickListener(v -> {

                ExoPlayerManager.toggleMute();

                holder.btnMute.setImageResource(
                        ExoPlayerManager.isMuted()
                                ? R.drawable.volume_mute
                                : R.drawable.volume
                );
            });

            // load thumbnail
            Glide.with(holder.storyImage.getContext())
                    .load(item.getUri())
                    .frame(1000)
                    .centerCrop()
                    .into(holder.storyImage);

            // only attach player if this is playing story
            if (position == currentPlayingPosition) {
                holder.playerView.setVisibility(View.VISIBLE);
                holder.storyImage.setVisibility(View.GONE);
                ExoPlayerManager.attachPlayer(holder.playerView);
            } else {
                holder.playerView.setPlayer(null);
            }
        }
    }

    @Override
    public void onViewRecycled(@NonNull StoryVH holder) {
        super.onViewRecycled(holder);
        holder.playerView.setPlayer(null);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class StoryVH extends RecyclerView.ViewHolder {

        PhotoView storyImage;
        PlayerView playerView;

        ImageView btnMute;

        StoryVH(@NonNull View itemView) {
            super(itemView);
            storyImage = itemView.findViewById(R.id.storyImage);
            playerView = itemView.findViewById(R.id.playerView);
            btnMute = itemView.findViewById(R.id.btnMute);
        }
    }


    @OptIn(markerClass = UnstableApi.class)
    public void playVideoAt(int position, ViewPager2 viewPager) {

        if (position < 0 || position >= list.size()) return;

        MediaItem item = list.get(position);

        // if image, stop video
        if (!"video".equalsIgnoreCase(item.getType())) {
            currentPlayingPosition = -1;
            ExoPlayerManager.pause();
            if (progressBar != null) progressBar.setVisibility(View.GONE);
            return;
        }

        if (currentPlayingPosition == position) return;

        currentPlayingPosition = position;

        RecyclerView recyclerView = (RecyclerView) viewPager.getChildAt(0);
        RecyclerView.ViewHolder vh = recyclerView.findViewHolderForAdapterPosition(position);

        if (!(vh instanceof StoryVH)) return;

        StoryVH holder = (StoryVH) vh;

        holder.storyImage.setVisibility(View.VISIBLE);
        holder.playerView.setVisibility(View.VISIBLE);

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        ExoPlayerManager.playVideo(
                holder.itemView.getContext(),
                holder.playerView,
                item.getUri(),
                () -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);

                    holder.storyImage.setVisibility(View.GONE);
                    holder.playerView.setVisibility(View.VISIBLE);

                    holder.playerView.setUseController(true);

                    holder.playerView.setOnClickListener(v -> {
                        if (holder.playerView.isControllerFullyVisible()) {
                            holder.playerView.hideController();
                        } else {
                            holder.playerView.showController();
                        }
                    });
                },
                () -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (onVideoEnd != null) onVideoEnd.run();
                }
        );
    }

    public void stopVideo() {
        currentPlayingPosition = -1;
        ExoPlayerManager.pause();
        if (progressBar != null) progressBar.setVisibility(View.GONE);
    }
}
