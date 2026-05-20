package com.genz.genztalks.adapter;


import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.activities.followers.followerActivity;
import com.genz.genztalks.activities.following.followingActivity;
import com.genz.genztalks.activities.post.MyPostActivity;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.suggestData;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class profileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final int postCount;
    private final ImagePickerCallback imagePickerCallback;

    private final MainViewModel viewModel;

    private profileData profileData;

    private postData postData;

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_SUGGESTION = 1;
    private static final int TYPE_POST = 2;

    private LogoutCallback logoutCallback;
    private static final int TYPE_PROFILE = 1;
    private static final int TYPE_BANNER = 2;

    private OnShareProfileClickListener shareListener;

    private List<suggestData> suggestionList = new ArrayList<>();

    private OnSuggestionFollowListener suggestionFollowListener;

    private List<postData> postList = new ArrayList<>();


    public interface ImagePickerCallback {
        void pickImage(ImageView targetImageView, int type);
    }

    public interface LogoutCallback {
        void onLogoutClick();
    }


    public interface OnShareProfileClickListener {
        void onShareProfileClick(int userId);
    }

    public void setOnShareProfileClickListener(OnShareProfileClickListener listener) {
        this.shareListener = listener;
    }

    public profileAdapter(int postCount, ImagePickerCallback callback, MainViewModel viewModel) {
        this.postCount = postCount;
        this.imagePickerCallback = callback;
        this.viewModel = viewModel;
    }

    public void setProfileData(profileData data) {
        this.profileData = data;
        notifyItemChanged(0);
    }

    public void setLogoutCallback(LogoutCallback logoutCallback) {
        this.logoutCallback = logoutCallback;
    }

    public void setSuggestions(List<suggestData> list) {
        this.suggestionList = list;
        notifyItemChanged(1);
    }

    public void setPostList(List<postData> list) {
        this.postList = list;
        notifyDataSetChanged();
    }

    public interface OnSuggestionFollowListener {
        void onSuggestionFollowClick(suggestData model, int position);
    }

    public void setSuggestionFollowListener(OnSuggestionFollowListener listener) {
        this.suggestionFollowListener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        if (position == 0) return TYPE_HEADER;

        if (suggestionList != null && !suggestionList.isEmpty()) {
            if (position == 1) return TYPE_SUGGESTION;
            return TYPE_POST;
        } else {
            return TYPE_POST;
        }
    }


    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.profile_header, parent, false);
            return new HeaderViewHolder(
                    view,
                    imagePickerCallback,
                    logoutCallback
            );

        } else if (viewType == TYPE_SUGGESTION) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_suggestions, parent, false);
            return new SuggestionViewHolder(view);

        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.grid_post, parent, false);
            return new PostViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(profileData, shareListener);

        } else if (holder instanceof SuggestionViewHolder) {
            ((SuggestionViewHolder) holder).bind(suggestionList, suggestionFollowListener);

        } else if (holder instanceof PostViewHolder) {
            int postPosition = position - 1;
            if (suggestionList != null && !suggestionList.isEmpty()) {
                postPosition = position - 2;
            }

            if (postPosition >= 0 && postPosition < postList.size()) {
                ((PostViewHolder) holder).bind(postList.get(postPosition));
            }
        }
    }

    @Override
    public int getItemCount() {
        int count = 1; // header

        if (suggestionList != null && !suggestionList.isEmpty()) {
            count += 1;
        }

        count += postList.size();
        return count;
    }

    public  class HeaderViewHolder extends RecyclerView.ViewHolder {


        private final ImageView profileimg, banner,isPrivate;

        private final CardView star;

        private MaterialButton edit, share;
//        private MaterialButton tabPosts, tabMedia;
//        private View indicatorPosts, indicatorMedia;


        private final TextView followingCount, followinglabel, followersCount, followerlabel, postsCount, name, bio;

        public HeaderViewHolder(@NonNull View itemView, ImagePickerCallback callback, LogoutCallback logoutCallback) {
            super(itemView);

            profileimg = itemView.findViewById(R.id.profileimg);
            banner = itemView.findViewById(R.id.banner);
            followersCount = itemView.findViewById(R.id.tvFollowersCount);
            followerlabel = itemView.findViewById(R.id.tvFollowersLabel);
            followingCount = itemView.findViewById(R.id.FollowingCount);
            followinglabel = itemView.findViewById(R.id.tvFollowingLabel);
            postsCount = itemView.findViewById(R.id.tvPostsCount);
            name = itemView.findViewById(R.id.name);
//            username = itemView.findViewById(R.id.username);
            bio = itemView.findViewById(R.id.bio);
            isPrivate = itemView.findViewById(R.id.isPrivate);
            edit = itemView.findViewById(R.id.EditCard);
            share = itemView.findViewById(R.id.shareProfile);
            star = itemView.findViewById(R.id.star);
//            tabPosts = itemView.findViewById(R.id.tabPosts);
//            tabMedia = itemView.findViewById(R.id.tabMedia);
//            indicatorPosts = itemView.findViewById(R.id.indicatorPosts);
//            indicatorMedia = itemView.findViewById(R.id.indicatorMedia);

            edit.setOnClickListener(v -> {
                Context context = itemView.getContext();
                Intent intent = new Intent(context, editActivity.class);
                context.startActivity(intent);
            });


            followingCount.setOnClickListener(view -> {
                Context context = itemView.getContext();
                Intent intent = new Intent(context, followingActivity.class);
                context.startActivity(intent);
            });

            followinglabel.setOnClickListener(view -> {
                Context context = itemView.getContext();
                Intent intent = new Intent(context, followingActivity.class);
                context.startActivity(intent);
            });

            followersCount.setOnClickListener(view -> {
                Context context = itemView.getContext();

                Intent intent = new Intent(context, followerActivity.class);

                context.startActivity(intent);
            });

            followerlabel.setOnClickListener(view -> {
                Context context = itemView.getContext();

                Intent intent = new Intent(context, followerActivity.class);

                context.startActivity(intent);
            });


            profileimg.setOnClickListener(v -> {
                profileimg.animate()
                        .scaleX(0.96f)
                        .scaleY(0.96f)
                        .setDuration(90)
                        .setInterpolator(new AccelerateDecelerateInterpolator())
                        .withEndAction(() -> profileimg.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(120)
                                .setInterpolator(new AccelerateDecelerateInterpolator())
                                .withEndAction(() -> {
                                    if (callback != null) {
                                        callback.pickImage(profileimg, TYPE_PROFILE);
                                    }
                                })
                                .start())
                        .start();
            });

            banner.setOnClickListener(v -> {
                if (callback != null)
                    callback.pickImage(banner, TYPE_BANNER);
            });

//            tabPosts.setOnClickListener(v -> setActiveTab(0, true));
//            tabMedia.setOnClickListener(v -> setActiveTab(1, true));
//            setActiveTab(0, false);
        }

        public void bind(profileData userProfile,OnShareProfileClickListener shareListener) {
            if (userProfile == null) return;
            {
                followersCount.setText(String.valueOf(userProfile.getFollowersCount()));
                followingCount.setText(String.valueOf(userProfile.getFollowingCount()));
                postsCount.setText(String.valueOf(userProfile.getPostsCount()));
                name.setText(userProfile.getFullName());
//                username.setText(userProfile.getUsername());
                bio.setText(userProfile.getBio());

                int isPrivateAccount = userProfile.getIsPrivate();


                String avatarUrl = userProfile.getAvatarUrl();
                String bannerUrl = userProfile.getBannerUrl();

                if (avatarUrl != null && !avatarUrl.startsWith("http")) {
                    avatarUrl = ApiConstants.IMAGE_BASE_URL + avatarUrl;
                }

                if (bannerUrl != null && !bannerUrl.startsWith("http")) {
                    bannerUrl = ApiConstants.IMAGE_BASE_URL + bannerUrl;
                }

                if (userProfile.getIsFav() == 1) {
                    star.setVisibility(View.VISIBLE);
                } else {
                    star.setVisibility(View.GONE);
                }

                share.setOnClickListener(v -> {
                    if (shareListener != null && userProfile != null) {
                        shareListener.onShareProfileClick(userProfile.getId());
                    }
                });

                if (isPrivateAccount == 1) {
                    isPrivate.setVisibility(View.VISIBLE);
                } else {
                    isPrivate.setVisibility(View.GONE);
                }

                profileimg.setImageDrawable(null);
                banner.setImageDrawable(null);

                Glide.with(itemView.getContext())
                        .load(avatarUrl)
                        .placeholder(R.drawable.logo)
                        .error(R.drawable.logo)
                        .centerCrop()
                        .into(profileimg);


                Glide.with(itemView.getContext())
                        .load(bannerUrl)
                        .placeholder(R.drawable.logo)
                        .error(R.drawable.logo)
                        .centerCrop()
                        .into(banner);

            }
        }

//        private void setActiveTab(int index, boolean animate) {
//            updateTabVisual(tabPosts, indicatorPosts, index == 0, animate);
//            updateTabVisual(tabMedia, indicatorMedia, index == 1, animate);
//        }

        private void updateTabVisual(MaterialButton tab, View indicator, boolean selected, boolean animate) {
            int activeColor = ContextCompat.getColor(itemView.getContext(), R.color.auth_text_primary);
            int inactiveColor = ContextCompat.getColor(itemView.getContext(), R.color.auth_text_secondary);
            int color = selected ? activeColor : inactiveColor;
            tab.setTextColor(color);
            tab.setIconTint(ColorStateList.valueOf(color));

            if (selected) {
                indicator.setVisibility(View.VISIBLE);
                if (animate) {
                    indicator.setAlpha(0f);
                    indicator.setScaleX(0.7f);
                    indicator.animate().alpha(1f).scaleX(1f).setDuration(180).start();
                } else {
                    indicator.setAlpha(1f);
                    indicator.setScaleX(1f);
                }
            } else {
                indicator.setVisibility(View.INVISIBLE);
            }
        }
    }

    public static class SuggestionViewHolder extends RecyclerView.ViewHolder {

        RecyclerView recyclerView;
        SuggestionAdapter adapter;

        public SuggestionViewHolder(@NonNull View itemView) {
            super(itemView);
            recyclerView = itemView.findViewById(R.id.suggestionsRecycler);

            recyclerView.setLayoutManager(
                    new LinearLayoutManager(
                            itemView.getContext(),
                            LinearLayoutManager.HORIZONTAL,
                            false
                    )
            );
        }

        public void bind(List<suggestData> list, OnSuggestionFollowListener listener) {

            if (adapter == null) {
                adapter = new SuggestionAdapter(list);
                recyclerView.setAdapter(adapter);
            }

            adapter.setOnFollowClickListener((model, position) -> {
                if (listener != null) {
                    listener.onSuggestionFollowClick(model, position);
                }
            });

            adapter.notifyDataSetChanged();
        }
    }


    // Post ViewHolder
    public static class PostViewHolder extends RecyclerView.ViewHolder {
        private final ImageView postImage, icon;
//        private final TextView likeText, commentText,shareText, errorText;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            postImage = itemView.findViewById(R.id.postImage);
//            likeText = itemView.findViewById(R.id.likeText);
//            commentText = itemView.findViewById(R.id.commentText);
//            errorImg = itemView.findViewById(R.id.ErrorImg);
//            errorText = itemView.findViewById(R.id.ErrorText);
//            shareText = itemView.findViewById(R.id.shareText);
            icon = itemView.findViewById(R.id.imgVideoIcon);
        }

        public void bind(postData post) {

            if (post == null || post.getMediaUrl() == null || post.getMediaUrl().isEmpty())
                return;

            List<String> mediaList = new ArrayList<>();

            for (MediaData media : post.getMediaUrl()) {

                if (media != null && media.getUrl() != null) {

                    String url = media.getUrl();

                    if (!url.startsWith("http")) {
                        url = ApiConstants.IMAGE_BASE_URL + url;
                    }

                    mediaList.add(url);
                }
            }

            if (mediaList.isEmpty()) return;

            // Use first media for preview
            String firstMedia = mediaList.get(0);

            // Detect video properly
            boolean isVideo = false;

            if (post.getType() != null &&
                    post.getType().equalsIgnoreCase("video")) {

                isVideo = true;

            } else {
                // fallback detection by extension
                String lower = firstMedia.toLowerCase();
                if (lower.endsWith(".mp4") ||
                        lower.endsWith(".mkv") ||
                        lower.endsWith(".webm") ||
                        lower.endsWith(".3gp")) {

                    isVideo = true;
                }
            }


            icon.setVisibility(isVideo ? View.VISIBLE : View.GONE);

            Glide.with(itemView.getContext())
                    .load(firstMedia)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .centerCrop()
                    .into(postImage);

            postImage.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), MyPostActivity.class);
                intent.putExtra("POST_ID", post.getId());
                itemView.getContext().startActivity(intent);
            });

            // Optional counts
//    likeText.setText(String.valueOf(post.getLikesCount()));
//    commentText.setText(String.valueOf(post.getCommentsCount()));
//    shareText.setText(String.valueOf(post.getSharesCount()));
        }


    }
}
