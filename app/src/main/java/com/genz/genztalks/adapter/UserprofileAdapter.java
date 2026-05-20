package com.genz.genztalks.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.chat.ChatActivity;
import com.genz.genztalks.activities.followers.UserFollowerActivity;
import com.genz.genztalks.activities.followers.followerActivity;
import com.genz.genztalks.activities.following.UserFollowingActivity;
import com.genz.genztalks.activities.following.followingActivity;
import com.genz.genztalks.activities.post.UserPostActivity;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.helper.FullScreenImageActivity;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.suggestData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.FollowResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;


public class UserprofileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final MainViewModel viewModel;

    private profileData profileData;

    private postData postData;

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_SUGGESTION = 1;
    private static final int TYPE_POST = 2;

    private List<suggestData> suggestionList = new ArrayList<>();

    private boolean isFollowLoading = false;
    private FollowResponse followResponse;

    private OnFollowClickListener followClickListener;

    private OnSuggestionFollowListener suggestionFollowListener;


    public void setFollowLoading(boolean loading) {
        this.isFollowLoading = loading;
        notifyItemChanged(0  );
    }

    private List<postData> postList = new ArrayList<>();



    public UserprofileAdapter(MainViewModel viewModel, OnFollowClickListener listener) {
        this.viewModel = viewModel;
        this.followClickListener = listener;
    }

    public profileData getProfileData() {
        return profileData;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setProfileData(profileData data) {
        this.profileData = data;
        notifyItemChanged(0);
    }


    public void setSuggestions(List<suggestData> list) {
        this.suggestionList = list;
        notifyItemChanged(1);
    }


    public interface OnFollowClickListener {
        void onFollowClick();

        void onUnfollowClick();

        void onCancelRequestClick();

        void onUnblockClick();
    }



    public interface OnSuggestionFollowListener {
        void onSuggestionFollowClick(suggestData model, int position);
    }

    public void setSuggestionFollowListener(OnSuggestionFollowListener listener) {
        this.suggestionFollowListener = listener;
    }

    public void setPostList(List<postData> list) {
        this.postList.clear();
        if (list != null) this.postList.addAll(list);
        notifyDataSetChanged();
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
                    .inflate(R.layout.user_profile_header, parent, false);
            return new HeaderViewHolder(view);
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
            ((HeaderViewHolder) holder).bind(profileData, followClickListener);
        } else if (holder instanceof SuggestionViewHolder) {
            ((SuggestionViewHolder) holder).bind(suggestionList, suggestionFollowListener);

        } else if (holder instanceof PostViewHolder) {

            boolean isBlocked = profileData != null &&
                    profileData.getBlocked() != null &&
                    profileData.getBlocked();

            if (isBlocked && holder instanceof PostViewHolder) {
                return;
            }

            int postPosition = position - 1;
            if (suggestionList != null && !suggestionList.isEmpty()) {
                postPosition = position - 2;
            }

            if (postPosition >= 0 && postPosition < postList.size()) {
                ((PostViewHolder) holder).bind(postList.get(postPosition));
            }
        }
    }

//    @Override
//    public int getItemCount() {
//        int count = 1;
//
//        if (suggestionList != null && !suggestionList.isEmpty()) {
//            count += 1;
//        }
//
//        count += postList.size();
//        return count;
//    }


    @Override
    public int getItemCount() {
        int count = 1;

        boolean isBlocked = profileData != null &&
                profileData.getBlocked() != null &&
                profileData.getBlocked();

        if (isBlocked) {
            return count;
        }

        if (suggestionList != null && !suggestionList.isEmpty()) {
            count += 1;
        }

        count += postList.size();
        return count;
    }

    private static void applyPrimaryFollowStyle(MaterialButton button) {
        if (button == null) return;
        Context ctx = button.getContext();
        button.setBackground(ContextCompat.getDrawable(ctx, R.drawable.bg_auth_login_button));
        button.setTextColor(ContextCompat.getColor(ctx, R.color.white));
    }

    private static void applySecondaryFollowStyle(MaterialButton button) {
        if (button == null) return;
        Context ctx = button.getContext();
        button.setBackground(ContextCompat.getDrawable(ctx, R.drawable.bg_secondary_profile_btn));
        button.setTextColor(ContextCompat.getColor(ctx, R.color.auth_text_primary));
    }

    public class HeaderViewHolder extends RecyclerView.ViewHolder {


        private final ImageView profileimg, banner, isPrivate,star;


        private MaterialButton followCard, msgCard;

        private final TextView followingCount, followersCount, followerlabel, followinglabel, postsCount, name, username, bio;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);

            profileimg = itemView.findViewById(R.id.profileimg);
            banner = itemView.findViewById(R.id.banner);
            followersCount = itemView.findViewById(R.id.tvFollowersCount);
            followingCount = itemView.findViewById(R.id.FollowingCount);
            followerlabel = itemView.findViewById(R.id.tvFollowersLabel);
            followinglabel = itemView.findViewById(R.id.tvFollowingLabel);
            postsCount = itemView.findViewById(R.id.tvPostsCount);
            name = itemView.findViewById(R.id.name);
            username = itemView.findViewById(R.id.username);
            bio = itemView.findViewById(R.id.bio);
            isPrivate = itemView.findViewById(R.id.isPrivate);
            followCard = itemView.findViewById(R.id.followCard);
            msgCard = itemView.findViewById(R.id.msgCard);
//            follow = itemView.findViewById(R.id.followText);
//            msg = itemView.findViewById(R.id.messageText);
            star = itemView.findViewById(R.id.star);


        }

        public void bind(profileData userProfile, OnFollowClickListener followClickListener) {
            if (userProfile == null) return;
            {

                UserprofileAdapter.this.profileData = userProfile;
                followersCount.setText(String.valueOf(userProfile.getFollowersCount()));
                followingCount.setText(String.valueOf(userProfile.getFollowingCount()));
                postsCount.setText(String.valueOf(userProfile.getPostsCount()));
                name.setText(userProfile.getFullName());
                username.setText(userProfile.getUsername());
                bio.setText(userProfile.getBio());

                boolean isBlocked = userProfile.getBlocked() != null && userProfile.getBlocked();


                profileimg.setOnClickListener(view -> {
                    Context context = itemView.getContext();
                    Intent intent = new Intent(context, FullScreenImageActivity.class);
                    intent.putExtra("USER_ID", userProfile.getId());
                    context.startActivity(intent);
                });

                if (!isBlocked) {
                    followingCount.setOnClickListener(view -> {
                        Context context = itemView.getContext();
                        Intent intent = new Intent(context, UserFollowingActivity.class);
                        intent.putExtra("USER_ID", userProfile.getId());
                        context.startActivity(intent);
                    });

                    followinglabel.setOnClickListener(view -> {
                        Context context = itemView.getContext();
                        Intent intent = new Intent(context, UserFollowingActivity.class);
                        intent.putExtra("USER_ID", userProfile.getId());
                        context.startActivity(intent);
                    });

                    followersCount.setOnClickListener(view -> {
                        Context context = itemView.getContext();
                        Intent intent = new Intent(context, UserFollowerActivity.class);
                        intent.putExtra("USER_ID", userProfile.getId());
                        context.startActivity(intent);
                    });

                    followerlabel.setOnClickListener(view -> {
                        Context context = itemView.getContext();
                        Intent intent = new Intent(context, UserFollowerActivity.class);
                        intent.putExtra("USER_ID", userProfile.getId());
                        context.startActivity(intent);
                    });

                } else {
                    // disable clicks
                    followingCount.setOnClickListener(null);
                    followinglabel.setOnClickListener(null);
                    followersCount.setOnClickListener(null);
                    followerlabel.setOnClickListener(null);
                }

                userLoginData user = SharedPref.getInstance(itemView.getContext()).getUser();
                int userId = user.getId();

                boolean isOwnProfile = userProfile.getId() == userId;

                int isPrivateAccount = userProfile.getIsPrivate();

                String avatarUrl = userProfile.getAvatarUrl();
                String bannerUrl = userProfile.getBannerUrl();

                if (avatarUrl != null && !avatarUrl.startsWith("http")) {
                    avatarUrl = ApiConstants.IMAGE_BASE_URL + avatarUrl;
                }

                if (bannerUrl != null && !bannerUrl.startsWith("http")) {
                    bannerUrl = ApiConstants.IMAGE_BASE_URL + bannerUrl;
                }

                if (isOwnProfile) {
                    followCard.setVisibility(View.GONE);
                    msgCard.setVisibility(View.GONE);
                } else {
                    followCard.setVisibility(View.VISIBLE);
                    msgCard.setVisibility(View.VISIBLE);
                }

                msgCard.setOnClickListener(view -> {
                    Context context = itemView.getContext();

                    boolean isFollowing = userProfile.getIsFollowing() != null && userProfile.getIsFollowing();

                    if (isBlocked) {
                        Toast.makeText(context, "Unblock this user to start chat conversation", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isFollowing) {
                        Intent intent = new Intent(context, ChatActivity.class);
                        intent.putExtra("receiverId", userProfile.getId());
                        context.startActivity(intent);
                    } else {
                        Toast.makeText(context, "Follow this user first", Toast.LENGTH_SHORT).show();
                    }
                });


                if (userProfile.getIsFav() == 1) {
                    star.setVisibility(View.VISIBLE);
                } else {
                    star.setVisibility(View.GONE);
                }

                if (isPrivateAccount == 1) {
                    isPrivate.setVisibility(View.VISIBLE);
                } else {
                    isPrivate.setVisibility(View.GONE);
                }




                if (isBlocked) {
                    followCard.setText("Unblock");
                    applyPrimaryFollowStyle(followCard);
                } else {
                    boolean following = userProfile.getIsFollowing() != null && userProfile.getIsFollowing();
                    boolean requested = userProfile.isRequested();

                    if (following) {
                        followCard.setText("Following");
                        applySecondaryFollowStyle(followCard);
                    } else if (userProfile.getIsPrivate() == 1 && requested) {
                        followCard.setText("Requested");
                        applySecondaryFollowStyle(followCard);
                    } else {
                        followCard.setText("Follow");
                        applyPrimaryFollowStyle(followCard);
                    }
                }


                followCard.setEnabled(true);

                followCard.setOnClickListener(v -> {

                    if (isFollowLoading) return;

                    profileData currentProfile = UserprofileAdapter.this.profileData;
                    if (currentProfile == null) return;

                    boolean isBlockedNow = currentProfile.getBlocked() != null && currentProfile.getBlocked();

                    if (isBlockedNow) {
                        if (followClickListener != null) {
                            followClickListener.onUnblockClick();
                        }
                        return;
                    }

                    Context context = itemView.getContext();

                    boolean currentFollowing = currentProfile.getIsFollowing() != null && currentProfile.getIsFollowing();
                    boolean currentRequested = (currentProfile.getIsPrivate() == 1 && currentProfile.isRequested());

                    int mainColor = ContextCompat.getColor(context, R.color.mainColor);

                    if (currentFollowing) {

                        TextView customTitle = new TextView(context);
                        customTitle.setText("Unfollow?");
                        customTitle.setPadding(60, 50, 60, 20);
                        customTitle.setTextSize(20);
                        customTitle.setTextColor(mainColor);
                        customTitle.setTypeface(null, android.graphics.Typeface.BOLD);

                        androidx.appcompat.app.AlertDialog dialog =
                                new androidx.appcompat.app.AlertDialog.Builder(context)
                                        .setCustomTitle(customTitle)
                                        .setMessage("Do you want to unfollow " + currentProfile.getFullName() + "?")
                                        .setPositiveButton("Unfollow", (d, which) -> {
                                            if (followClickListener != null) {
                                                followClickListener.onUnfollowClick();
                                            }
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .create();

                        dialog.show();

                        // background white
                        dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);

                        // message text black
                        TextView messageView = dialog.findViewById(android.R.id.message);
                        if (messageView != null) {
                            messageView.setTextColor(context.getResources().getColor(android.R.color.black));
                        }

                        // button text main color
                        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setTextColor(mainColor);
                        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(mainColor);


                    } else if (currentRequested) {

                        TextView customTitle = new TextView(context);
                        customTitle.setText("Cancel Request?");
                        customTitle.setPadding(60, 50, 60, 20);
                        customTitle.setTextSize(20);
                        customTitle.setTextColor(mainColor);
                        customTitle.setTypeface(null, android.graphics.Typeface.BOLD);

                        androidx.appcompat.app.AlertDialog dialog =
                                new androidx.appcompat.app.AlertDialog.Builder(context)
                                        .setCustomTitle(customTitle)
                                        .setMessage("Do you want to cancel follow request?")
                                        .setPositiveButton("Cancel Request", (d, which) -> {
                                            if (followClickListener != null) {
                                                followClickListener.onCancelRequestClick();
                                            }
                                        })
                                        .setNegativeButton("No", null)
                                        .create();

                        dialog.show();

                        // background white
                        dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);

                        // message text black
                        TextView messageView = dialog.findViewById(android.R.id.message);
                        if (messageView != null) {
                            messageView.setTextColor(context.getResources().getColor(android.R.color.black));
                        }

                        // button text main color
                        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setTextColor(mainColor);
                        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(mainColor);

                    } else {

                        if (followClickListener != null) {
                            followClickListener.onFollowClick();
                        }
                    }
                });



                followCard.setEnabled(!isFollowLoading);
                followCard.setAlpha(isFollowLoading ? 0.6f : 1f);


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

            // First media preview
            String firstMedia = mediaList.get(0);

            // Detect video properly
            boolean isVideo = false;

            if (post.getType() != null &&
                    post.getType().equalsIgnoreCase("video")) {

                isVideo = true;

            } else {
                // fallback detection by extension
                String lower = firstMedia.toLowerCase();
                if (lower.endsWith(".mp4")
                        || lower.endsWith(".mkv")
                        || lower.endsWith(".webm")
                        || lower.endsWith(".3gp")) {

                    isVideo = true;
                }
            }

            icon.setVisibility(isVideo ? View.VISIBLE : View.GONE);

            postImage.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), UserPostActivity.class);
                intent.putExtra("POST_ID", post.getId());
                intent.putExtra("USER_ID", post.getUserId());
                itemView.getContext().startActivity(intent);
            });

            Glide.with(itemView.getContext())
                    .load(firstMedia)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .centerCrop()
                    .into(postImage);
        }

    }
}

