package com.genz.genztalks.adapter;


import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.ui.PlayerView;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.utils.PreCacheUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.genz.genztalks.R;
import com.genz.genztalks.utils.ExoPlayerManager;
import java.util.ArrayList;
import java.util.List;

public class PostImageAdapter extends RecyclerView.Adapter<PostImageAdapter.MediaVH> {

    private  List<MediaData> mediaList;
    private int currentPlayingPosition = -1;
    private OnMediaClickListener listener;

    public interface OnMediaClickListener {
        void onMediaClick(String url, boolean isVideo);
    }

    public void setOnMediaClickListener(OnMediaClickListener listener) {
        this.listener = listener;
    }

    public List<MediaData> getMediaList() {
        return mediaList;
    }

    public PostImageAdapter(List<MediaData> mediaList) {
        this.mediaList = mediaList == null ? new ArrayList<>() : mediaList;
        setHasStableIds(true);
    }

    public void updateList(List<MediaData> newList) {
        List<MediaData> oldList = new ArrayList<>(this.mediaList);
        List<MediaData> safeNewList = newList == null ? new ArrayList<>() : new ArrayList<>(newList);
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return oldList.size();
            }

            @Override
            public int getNewListSize() {
                return safeNewList.size();
            }

            @Override
            public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                String oldUrl = oldList.get(oldItemPosition).getUrl();
                String newUrl = safeNewList.get(newItemPosition).getUrl();
                return String.valueOf(oldUrl).equals(String.valueOf(newUrl));
            }

            @Override
            public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                MediaData oldItem = oldList.get(oldItemPosition);
                MediaData newItem = safeNewList.get(newItemPosition);
                return String.valueOf(oldItem.getUrl()).equals(String.valueOf(newItem.getUrl()))
                        && String.valueOf(oldItem.getThumbnail()).equals(String.valueOf(newItem.getThumbnail()))
                        && String.valueOf(oldItem.getType()).equals(String.valueOf(newItem.getType()));
            }
        });
        this.mediaList = safeNewList;
        diffResult.dispatchUpdatesTo(this);
    }

    @Override
    public long getItemId(int position) {
        String url = mediaList.get(position).getUrl();
        return url == null ? position : url.hashCode();
    }


    @NonNull
    @Override
    public MediaVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_post_image, parent, false);
        return new MediaVH(view);
    }

    @OptIn(markerClass = UnstableApi.class)
    @Override
    public void onBindViewHolder(@NonNull MediaVH holder, @SuppressLint("RecyclerView") int position) {

        MediaData media = mediaList.get(position);

//        holder.playerView.setPlayer(null);
        holder.playerView.setVisibility(View.GONE);
        holder.postImage.setVisibility(View.VISIBLE);
        holder.postImage.setAlpha(1f);
        holder.playIcon.setVisibility(View.GONE);
        holder.videoProgress.setVisibility(View.GONE);
        String url = media.getUrl() != null ? media.getUrl() : "";
        String thumbnail = media.getThumbnail();



        if ("video".equalsIgnoreCase(media.getType()) || isVideo(url)) {

            holder.playIcon.setVisibility(View.VISIBLE);

            String thumbToLoad = thumbnail != null && !thumbnail.isEmpty()
                    ? thumbnail
                    : url;

            Glide.with(holder.postImage.getContext())
                    .load(thumbToLoad)
                    .centerCrop()
                    .thumbnail(0.25f)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .dontAnimate()
                    .placeholder(R.drawable.logo)
                    .into(holder.postImage);

        } else {

            Glide.with(holder.postImage.getContext())
                    .load(url)
                    .centerCrop()
                    .thumbnail(0.25f)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .dontAnimate()
                    .placeholder(R.drawable.logo)
                    .into(holder.postImage);
        }


    }


    @Override
    public void onViewRecycled(@NonNull MediaVH holder) {
        super.onViewRecycled(holder);

        if (holder.getAdapterPosition() == currentPlayingPosition) {
            stopCurrentVideo(holder);
        }
    }

//    public void releaseAllPlayers() {
//        stopCurrentVideo();
//    }

    public void releaseAllPlayers() {

        currentPlayingPosition = -1;
        ExoPlayerManager.stop();
//        ExoPlayerManager.release();
    }



    @Override
    public int getItemCount() {
        return mediaList.size();
    }

    @OptIn(markerClass = UnstableApi.class)
    public void playVideoAt(int position, RecyclerView recyclerView) {

        if (position < 0 || position >= mediaList.size()) return;

        MediaData media = mediaList.get(position);
        String url = media.getUrl();

        if (!"video".equalsIgnoreCase(media.getType()) && !isVideo(url)) {
            stopCurrentVideo();
            return;
        }

        if (currentPlayingPosition == position) return;

        stopCurrentVideo();
        currentPlayingPosition = position;

        RecyclerView.ViewHolder vh =
                recyclerView.findViewHolderForAdapterPosition(position);

        if (!(vh instanceof MediaVH)) return;

        MediaVH holder = (MediaVH) vh;

        holder.videoProgress.setVisibility(View.VISIBLE);
        holder.playIcon.setVisibility(View.GONE);
        holder.postImage.setVisibility(View.VISIBLE);
        holder.playerView.setVisibility(View.VISIBLE);

        holder.playerView.setUseController(false);

        ExoPlayerManager.playVideo(
                holder.itemView.getContext(),
                holder.playerView,
                url,
                () -> {
                    holder.videoProgress.setVisibility(View.GONE);

                    // Hide thumbnail ONLY now
                    holder.postImage.animate()
                            .alpha(0f)
                            .setDuration(200)
                            .withEndAction(() -> holder.postImage.setVisibility(View.GONE))
                            .start();
                },
                () -> {
                    // ERROR
                    holder.videoProgress.setVisibility(View.GONE);
                    holder.playIcon.setVisibility(View.VISIBLE);
                    holder.postImage.setVisibility(View.VISIBLE);
                }
        );

        preCacheNextVideos(position, holder);
    }

    public void stopCurrentVideo() {
        currentPlayingPosition = -1;
//        ExoPlayerManager.pause();
        ExoPlayerManager.stop();
    }


    private void preCacheNextVideos(int position, MediaVH holder) {

        if (position + 1 < mediaList.size()) {

            MediaData next = mediaList.get(position + 1);

            if ("video".equalsIgnoreCase(next.getType()) || isVideo(next.getUrl())) {
                PreCacheUtils.preCacheVideo(
                        holder.itemView.getContext(),
                        next.getUrl()
                );
            }
        }

        if (position + 2 < mediaList.size()) {

            MediaData next2 = mediaList.get(position + 2);

            if ("video".equalsIgnoreCase(next2.getType()) || isVideo(next2.getUrl())) {
                PreCacheUtils.preCacheVideo(
                        holder.itemView.getContext(),
                        next2.getUrl()
                );
            }
        }
    }

    private void stopCurrentVideo(MediaVH holder) {
        holder.playerView.setPlayer(null);
        holder.playerView.setVisibility(View.GONE);
        holder.postImage.setVisibility(View.VISIBLE);
        holder.playIcon.setVisibility(View.VISIBLE);
        holder.videoProgress.setVisibility(View.GONE);
//        ExoPlayerManager.pause();
        currentPlayingPosition = -1;
        ExoPlayerManager.stop();
    }

    static class MediaVH extends RecyclerView.ViewHolder {
        PlayerView playerView;
        ImageView postImage, playIcon;

        ProgressBar videoProgress;

        MediaVH(@NonNull View itemView) {
            super(itemView);
            playerView = itemView.findViewById(R.id.playerView);
            postImage = itemView.findViewById(R.id.postImage);
            playIcon = itemView.findViewById(R.id.playIcon);
            videoProgress = itemView.findViewById(R.id.videoProgress);

        }
    }

    private boolean isVideo(String url) {
        if (url == null) return false;

        url = url.toLowerCase();
        return url.endsWith(".mp4") ||
                url.endsWith(".m3u8") ||
                url.endsWith(".mpd") ||
                url.endsWith(".mov");
    }
}
