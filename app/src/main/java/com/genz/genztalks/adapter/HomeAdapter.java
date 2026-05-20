package com.genz.genztalks.adapter;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.notification.NotificationActivity;
import com.genz.genztalks.activities.search.searchActivity;
import com.genz.genztalks.activities.story.CreateStoryActivity;
import com.genz.genztalks.activities.story.MyStoryActivity;
import com.genz.genztalks.helper.FullScreenMediaActivity;
import com.genz.genztalks.helper.UnreadState;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.StoriesData;
import com.genz.genztalks.model.data.feedData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.network.ApiConstants;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.relex.circleindicator.CircleIndicator3;

public class HomeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_STORY = 1;
    private static final int TYPE_POST = 2;


    private static int currentlyPlayingPost = -1;
    private static int currentlyPlayingMedia = -1;

    private int notificationCount = 0;

    private static final HashMap<Integer, Integer> pagerState = new HashMap<>();


    // STORY TYPES
    private static final int TYPE_MY_STORY = 0;
    private static final int TYPE_USER_STORY = 1;

    private profileData profileData;
    //    private final ImageCallback imageCallback;
    private final List<feedData> postList = new ArrayList<>();
    private OnLikeClickListener likeListener;
    private OnShareClickListener shareClickListener;

    private OnStoryClickListener storyClickListener;
    private OnProfileClickListener profileClickListener;
    private OnReportClickListener reportListener;

    private OnDeleteClickListener deleteListener;

    private final HashSet<Integer> likeInProgressSet = new HashSet<>();

    private StoryAdapter storyAdapter;


    private OnSaveClickListener saveListener;
    private static long lastLikeTapTime = 0;

    private OnCommentClickListener commentListener;

    private List<StoriesData> storyList;

    public interface OnProfileClickListener {
        void onProfileClick(int userId);
    }

    public int getPostCount() {
        return postList == null ? 0 : postList.size();
    }


    public void clearFeed() {
        postList.clear();
        notifyDataSetChanged();
    }

    public feedData getPostAt(int position) {
        if (position < 0 || position >= postList.size()) return null;
        return postList.get(position);
    }

    public void removePost(int position) {

        if (position < 0 || position >= postList.size()) return;

        postList.remove(position);

        int adapterPos = position + 2;

        notifyItemRemoved(adapterPos);

        notifyItemRangeChanged(adapterPos, getItemCount() - adapterPos);
    }


    public void setPostList(List<feedData> posts, boolean isFirstPage) {

        if (posts == null || posts.isEmpty()) return;

        if (isFirstPage) {
            postList.clear();
            postList.addAll(posts);
            notifyDataSetChanged();
        } else {
            int start = postList.size();
            postList.addAll(posts);
            notifyItemRangeInserted(start + 2, posts.size());
        }
    }


    public interface OnStoryClickListener {
        void onStoryClick(int userId);
    }


    public void setOnStoryClickListener(OnStoryClickListener listener) {
        this.storyClickListener = listener;
    }

    public interface OnShareClickListener {
        void onShareClick(feedData model, int position);
    }

    public interface OnReportClickListener {
        void onReportClick(feedData model);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(feedData model, int position);
    }

    public interface OnLikeClickListener {
        void onLikeClick(feedData model, int position);
    }

    public interface OnSaveClickListener {
        void onSaveClick(feedData model, int position);
    }

    public interface OnCommentClickListener {
        void onCommentClick(feedData model, int position);
    }

    public void setOnCommentClickListener(OnCommentClickListener listener) {
        this.commentListener = listener;
    }

    public interface ImageCallback {
        void pickImage(ImageView targetImageView, int type);
    }

    public void setNotificationCount(int count) {
        this.notificationCount = count;
        notifyItemChanged(0);
    }


    @Override
    public int getItemCount() {
        return 2 + postList.size();
    }


    public void setProfileData(profileData profileData) {
        this.profileData = profileData;
        notifyItemChanged(0);
        notifyItemChanged(1);
    }


    public void setStories(List<StoriesData> stories) {

        if (stories != null) {
            storyList.clear();
            storyList.addAll(stories);
        }

        if (profileData == null) {
            notifyItemChanged(1);
            return;
        }

        if (storyAdapter == null) {
            storyAdapter = new StoryAdapter(profileData, storyList, this);
            notifyItemChanged(1);
        } else {
            storyAdapter.updateStories(storyList);
        }
    }


    public void markStoryAsViewed(int userId) {
        if (storyAdapter != null) {
            storyAdapter.markStoryAsViewed(userId);
        }
    }

    private int myUserId;


    @Override
    public int getItemViewType(int position) {
        if (position == 0) return TYPE_HEADER;
        if (position == 1) return TYPE_STORY;
        return TYPE_POST;
    }

    public HomeAdapter(int myUserId,OnLikeClickListener likeListener, OnCommentClickListener commentListener, OnSaveClickListener saveListener, OnShareClickListener shareClickListener, OnProfileClickListener listener, OnReportClickListener reportListener,OnDeleteClickListener deleteListener) {
        this.myUserId = myUserId;
        this.likeListener = likeListener;
        this.commentListener = commentListener;
        this.saveListener = saveListener;
        this.shareClickListener = shareClickListener;
        this.profileClickListener = listener;
        this.reportListener = reportListener;
        this.deleteListener = deleteListener;
        this.storyList = new ArrayList<>();
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        if (position == 0) return Long.MIN_VALUE;
        if (position == 1) return Long.MIN_VALUE + 1;
        feedData post = postList.get(position - 2);
//        return post != null && post.getId() != null ? post.getId() : position;
        return post.getId();
    }


    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        LayoutInflater inflater = LayoutInflater.from(parent.getContext());

        if (viewType == TYPE_HEADER) {
            return new HeaderVH(
                    inflater.inflate(R.layout.item_home_header, parent, false)
//                    imageCallback
            );
        } else if (viewType == TYPE_STORY) {
            return new StorySectionVH(inflater.inflate(
                    R.layout.item_story, parent, false));
        } else {
            return new PostVH(inflater.inflate(
                    R.layout.item_posts, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).bind(profileData,notificationCount);

        } else if (holder instanceof StorySectionVH) {
            ((StorySectionVH) holder).bind(profileData, storyList);

        } else if (holder instanceof PostVH) {
            int postPosition = position - 2;
            ((PostVH) holder).bind(postList.get(postPosition), likeListener, commentListener, saveListener, shareClickListener, profileClickListener,reportListener, deleteListener,this);
        }
    }


    @Override
    public void onViewRecycled(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewRecycled(holder);

        if (holder instanceof PostVH) {
            PostVH vh = (PostVH) holder;

            if (vh.mediaAdapter != null) {
                vh.mediaAdapter.stopCurrentVideo();
//                vh.mediaAdapter.releaseAllPlayers();
            }

            if (vh.pageChangeCallback != null) {
                vh.viewPager.unregisterOnPageChangeCallback(vh.pageChangeCallback);
                vh.pageChangeCallback = null;
            }
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewDetachedFromWindow(holder);

        if (holder instanceof PostVH) {
            PostVH vh = (PostVH) holder;

//            if (vh.mediaAdapter != null) {
//                vh.mediaAdapter.stopCurrentVideo();
//            }

            if (vh.getBindingAdapterPosition() == currentlyPlayingPost + 2) {
                vh.mediaAdapter.stopCurrentVideo();
            }
        }
    }


    static class HeaderVH extends RecyclerView.ViewHolder {

        private final ImageView  search, bell;
        private final TextView hello, name,badge;

        HeaderVH(@NonNull View itemView) {
            super(itemView);

//            pic = itemView.findViewById(R.id.Profile);
            search = itemView.findViewById(R.id.Search);
            bell = itemView.findViewById(R.id.Notification);
            hello = itemView.findViewById(R.id.txtHello);
            name = itemView.findViewById(R.id.txtName);
            badge = itemView.findViewById(R.id.badge);


            search.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), searchActivity.class);
                itemView.getContext().startActivity(intent);
            });

            bell.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), NotificationActivity.class);
                itemView.getContext().startActivity(intent);


                UnreadState.setNotification(0);
            });



        }

        void bind(profileData userProfile, int notificationCount) {
            if (userProfile == null) return;

            String fullName = userProfile.getFullName() == null ? "" : userProfile.getFullName().trim();
            hello.setText(fullName.isEmpty() ? "Hello!" : "Hello, " + fullName + ".");
            name.setVisibility(View.GONE);

            if (notificationCount > 0) {
                badge.setVisibility(View.VISIBLE);
                badge.setText(notificationCount > 99 ? "99+" : String.valueOf(notificationCount));
            } else {
                badge.setVisibility(View.GONE);
            }

            String avatarUrl = userProfile.getAvatarUrl();
            if (avatarUrl != null && !avatarUrl.startsWith("http")) {
                avatarUrl = ApiConstants.IMAGE_BASE_URL + avatarUrl;
            }

//            Glide.with(itemView.getContext())
//                    .load(avatarUrl)
//                    .placeholder(R.drawable.logo)
//                    .error(R.drawable.logo)
//                    .centerCrop()
//                    .into(pic);
        }
    }


    public class StorySectionVH extends RecyclerView.ViewHolder {

        RecyclerView storyRecycler;

        StorySectionVH(View itemView) {
            super(itemView);
            storyRecycler = itemView.findViewById(R.id.storyRecycler);
            storyRecycler.setLayoutManager(
                    new LinearLayoutManager(itemView.getContext(),
                            LinearLayoutManager.HORIZONTAL, false));
        }

        void bind(profileData myProfile, List<StoriesData> stories) {

            if (HomeAdapter.this.storyAdapter == null && myProfile != null) {
                HomeAdapter.this.storyAdapter = new StoryAdapter(myProfile, stories, HomeAdapter.this);

            }

            if (storyRecycler.getAdapter() == null) {
                storyRecycler.setAdapter(HomeAdapter.this.storyAdapter);
            }

            if (HomeAdapter.this.storyAdapter != null && stories != null) {
                HomeAdapter.this.storyAdapter.updateStories(stories);
            }
        }

    }


    static class StoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final profileData myProfile;
        private final HomeAdapter adapterRef;
        private final List<StoriesData> userStories = new ArrayList<>();
        private StoriesData myStory;


        StoryAdapter(profileData myProfile, List<StoriesData> stories, HomeAdapter adapterRef) {
            this.myProfile = myProfile;
            this.adapterRef = adapterRef;
            updateStories(stories);
        }

        @Override
        public int getItemCount() {
            return 1 + userStories.size();
        }


        @Override
        public int getItemViewType(int position) {
            return position == 0 ? TYPE_MY_STORY : TYPE_USER_STORY;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {

            LayoutInflater inflater = LayoutInflater.from(parent.getContext());

            if (viewType == TYPE_MY_STORY) {
                return new MyStoryVH(
                        inflater.inflate(R.layout.mystory_layout, parent, false));
            } else {
                return new UserStoryVH(
                        inflater.inflate(R.layout.stories_layout, parent, false));
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

            if (holder instanceof MyStoryVH) {
                ((MyStoryVH) holder).bind(myProfile, myStory);
            } else {
                ((UserStoryVH) holder).bind(userStories.get(position - 1), myProfile.getId(), adapterRef);
            }
        }


        public void updateStories(List<StoriesData> stories) {
            if (myProfile == null) return;
            userStories.clear();
            myStory = null;

            if (stories != null) {
                Set<Integer> addedUserIds = new HashSet<>();
                for (StoriesData story : stories) {
                    int userId = story.getUserId();
                    if (userId == myProfile.getId()) {
                        myStory = story;
                        continue;
                    }
                    if (!addedUserIds.contains(userId)) {
                        addedUserIds.add(userId);
                        userStories.add(story);
                    }
                }
            }
            notifyDataSetChanged();
        }

        public void markStoryAsViewed(int userId) {
            if (myProfile.getId() == userId && myStory != null && myStory.getIsViewed() != 1) {
                myStory.setIsViewed(1);
                notifyItemChanged(0);
                return;
            }

            for (int i = 0; i < userStories.size(); i++) {
                StoriesData s = userStories.get(i);
                if (s.getUserId() == userId && s.getIsViewed() != 1) {
                    s.setIsViewed(1);
                    notifyItemChanged(i + 1);
                    return;
                }
            }
        }

    }

    static class MyStoryVH extends RecyclerView.ViewHolder {

        private ImageView img;
        private TextView name;

        private CardView btn;

        private ImageView ring;

        MyStoryVH(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.storyimg);
            name = itemView.findViewById(R.id.storyName);
            ring = itemView.findViewById(R.id.storyRing);
            btn = itemView.findViewById(R.id.storyBtn);


            btn.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), CreateStoryActivity.class);
                itemView.getContext().startActivity(intent);
            });

            img.setOnClickListener(v -> {
                if (ring.getVisibility() == View.VISIBLE) {
                    itemView.getContext().startActivity(new Intent(itemView.getContext(), MyStoryActivity.class));
                } else {
                    Intent intent = new Intent(itemView.getContext(), CreateStoryActivity.class);
                    itemView.getContext().startActivity(intent);

                }
            });

        }

        void bind(profileData user, StoriesData myStory) {
            if (user == null) return;

            // Load profile pic (always visible)
            String url = user.getAvatarUrl();
            if (url != null && !url.isEmpty()) {
                if (!url.startsWith("http")) url = ApiConstants.IMAGE_BASE_URL + url;

                Glide.with(itemView.getContext())
                        .load(url)
                        .placeholder(R.drawable.logo)
                        .error(R.drawable.logo)
                        .centerCrop()
                        .into(img);
            } else {
                img.setImageResource(R.drawable.logo);
            }


            if (myStory == null) {
                ring.setVisibility(View.GONE);
            } else {
                ring.setVisibility(View.VISIBLE);

                if (myStory.getIsViewed() != null && myStory.getIsViewed() == 1) {
                    ring.setImageResource(R.drawable.story_ring_grey);
                } else {
                    ring.setImageResource(R.drawable.story_ring);
                }
            }

        }


    }


    static class UserStoryVH extends RecyclerView.ViewHolder {

        ImageView img;
        TextView name;

        private FrameLayout ring;

        UserStoryVH(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.storyImg);
            name = itemView.findViewById(R.id.storiesName);
            ring = itemView.findViewById(R.id.storyRing);
        }

        void bind(StoriesData story, int loggedInUserId, HomeAdapter adapterRef) {

            if (story == null) {
                ring.setVisibility(View.GONE);
                return;
            }


            img.setOnClickListener(v -> {
                if (adapterRef.storyClickListener != null) {
                    adapterRef.storyClickListener.onStoryClick(story.getUserId());
                }
            });

//            img.setOnClickListener(v -> {
//                Intent intent = new Intent(itemView.getContext(), UserStoryActivity.class);
//                intent.putExtra("USER_ID", story.getUserId());
//                itemView.getContext().startActivity(intent);
//            });


            name.setText(story.getFullName());


            if (story.getIsViewed() != null && story.getIsViewed() == 1) {
                ring.setBackgroundResource(R.drawable.story_ring_grey);
            } else {
                ring.setBackgroundResource(R.drawable.story_ring);
            }
            ring.setVisibility(View.VISIBLE);

            String url = story.getAvatarUrl();
            if (url != null && !url.startsWith("http")) {
                url = ApiConstants.IMAGE_BASE_URL + url;
            }

            Glide.with(itemView.getContext())
                    .load(url)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .centerCrop()
                    .into(img);
        }
    }


    static class PostVH extends RecyclerView.ViewHolder {

        ImageView profilePic, moreBtn, likeIcon, commentIcon, save, bigLike, shareIcon;
        TextView name, time, desc, like, comment, share, captionName, savetxt;
        ViewPager2 viewPager;
        CircleIndicator3 indicator;
        private Runnable singleTapRunnable;

        private GestureDetector gestureDetector;
        private RecyclerView vpRecycler;
        private boolean listenerAttached = false;

        private long lastDoubleTapTime = 0;

        private boolean pageCallbackAdded = false;
        ViewPager2.OnPageChangeCallback pageChangeCallback;


        PostImageAdapter mediaAdapter;

        PostVH(@NonNull View itemView) {
            super(itemView);

            profilePic = itemView.findViewById(R.id.postRes);
            name = itemView.findViewById(R.id.postName);
            time = itemView.findViewById(R.id.postActive);
            save = itemView.findViewById(R.id.saveBtn);
            savetxt = itemView.findViewById(R.id.saveText);
            desc = itemView.findViewById(R.id.postDescription);
            likeIcon = itemView.findViewById(R.id.likeBtn);
            commentIcon = itemView.findViewById(R.id.commentBtn);
            like = itemView.findViewById(R.id.likeText);
            comment = itemView.findViewById(R.id.commentText);
            share = itemView.findViewById(R.id.shareText);
            shareIcon = itemView.findViewById(R.id.shareBtn);
            captionName = itemView.findViewById(R.id.captionName);
            viewPager = itemView.findViewById(R.id.postViewPager);
            indicator = itemView.findViewById(R.id.dotsIndicator);
            moreBtn = itemView.findViewById(R.id.dots2);
            bigLike = itemView.findViewById(R.id.bigLike);


        }

        @SuppressLint("ClickableViewAccessibility")
        void bind(feedData model,
                  OnLikeClickListener likeListener,
                  OnCommentClickListener commentClickListener,
                  OnSaveClickListener saveClickListener,
                  OnShareClickListener shareClickListener,
                  OnProfileClickListener profileClickListener,
                  OnReportClickListener reportClickListener,
                  OnDeleteClickListener deleteClickListener,
                  HomeAdapter adapterRef) {

            name.setText(model.getFullName());
            captionName.setText(model.getFullName());
            time.setText(getTimeAgo(model.getCreatedAt()));

            String caption = model.getCaption();

            if (caption == null || caption.trim().isEmpty()) {
                desc.setVisibility(View.GONE);
                captionName.setVisibility(View.GONE);
            } else {
                desc.setVisibility(View.VISIBLE);
                captionName.setVisibility(View.VISIBLE);
                desc.setText(caption);
            }

            like.setText(String.valueOf(model.getLikesCount()));
            comment.setText(String.valueOf(model.getCommentsCount()));
            share.setText(String.valueOf(model.getSharesCount()));
            savetxt.setText(String.valueOf(model.getSavedCount()));

//            likeIcon.setImageResource(model.getIsLiked() == 1 ? R.drawable.red_like : R.drawable.heart_like);
//            likeIcon.setColorFilter(null);
//            save.setImageResource(model.getIsSaved() == 1 ? R.drawable.save2 : R.drawable.save);


            if (model.getIsLiked() == 1) {
                likeIcon.setImageResource(R.drawable.red_like);
                likeIcon.setColorFilter(null);
            } else {
                likeIcon.setImageResource(R.drawable.heart_like);
                likeIcon.setColorFilter(
                        ContextCompat.getColor(itemView.getContext(), R.color.auth_text_primary)
                );
            }

            if (model.getIsSaved() == 1) {

                save.setImageResource(R.drawable.save2);
                save.setColorFilter(null);

            } else {

                Drawable drawable = ContextCompat.getDrawable(itemView.getContext(), R.drawable.save).mutate();

                drawable.setColorFilter(
                        ContextCompat.getColor(itemView.getContext(), R.color.auth_text_primary),
                        PorterDuff.Mode.SRC_IN
                );

                save.setImageDrawable(drawable);
            }

            save.setColorFilter(null);
            share.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && shareClickListener != null) {
                    shareClickListener.onShareClick(model, pos - 2);
                }
            });

            shareIcon.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && shareClickListener != null) {
                    shareClickListener.onShareClick(model, pos - 2);
                }
            });



            moreBtn.setOnClickListener(v -> {

                Context context = v.getContext();

                BottomSheetDialog dialog = new BottomSheetDialog(context);
                View view = LayoutInflater.from(context)
                        .inflate(R.layout.bottom_sheet_layout2, null, false);


                TextView saveText = view.findViewById(R.id.Save);
                TextView reportText = view.findViewById(R.id.textReport);
                TextView deleteText = view.findViewById(R.id.textDelete);
                ImageView saveIcon = view.findViewById(R.id.SavePost);
                ImageView reportIcon = view.findViewById(R.id.imgReport);
                ImageView deleteIcon = view.findViewById(R.id.imgDelete);
                View saveRow = view.findViewById(R.id.saveRow);
                View reportRow = view.findViewById(R.id.reportRow);
                View deleteRow = view.findViewById(R.id.deleteRow);


                if (model.getUserId() == adapterRef.myUserId) {

                    // OWN POST → show delete, hide report
                    deleteRow.setVisibility(View.VISIBLE);
                    deleteText.setVisibility(View.VISIBLE);
                    deleteIcon.setVisibility(View.VISIBLE);

                    reportRow.setVisibility(View.GONE);
                    reportText.setVisibility(View.GONE);
                    reportIcon.setVisibility(View.GONE);

                } else {

                    // OTHER USER POST → show report, hide delete
                    reportRow.setVisibility(View.VISIBLE);
                    reportText.setVisibility(View.VISIBLE);
                    reportIcon.setVisibility(View.VISIBLE);

                    deleteRow.setVisibility(View.GONE);
                    deleteText.setVisibility(View.GONE);
                    deleteIcon.setVisibility(View.GONE);
                }



                if (model.getIsSaved() != null && model.getIsSaved() == 1) {
                    saveText.setText("Unsave");
                    saveIcon.setImageResource(R.drawable.save2);
//                    saveIcon.setColorFilter(null);
                } else {
                    saveText.setText("Save");
                    saveIcon.setImageResource(R.drawable.save);
//                    save.setColorFilter(
//                            ContextCompat.getColor(itemView.getContext(), R.color.auth_text_primary)
//                    );
                }


                reportText.setOnClickListener(click -> {

                    dialog.dismiss();

                    if (reportClickListener != null) {
                        reportClickListener.onReportClick(model);
                    }

                });
                reportRow.setOnClickListener(click -> {
                    dialog.dismiss();
                    if (reportClickListener != null) {
                        reportClickListener.onReportClick(model);
                    }
                });



                deleteText.setOnClickListener(click -> {

                    int pos = getBindingAdapterPosition();

                    dialog.dismiss();

                    if (deleteClickListener != null) {
                        deleteClickListener.onDeleteClick(model,pos - 2);
                    }

                });
                deleteRow.setOnClickListener(click -> {

                    int pos = getBindingAdapterPosition();
                    dialog.dismiss();
                    if (deleteClickListener != null) {
                        deleteClickListener.onDeleteClick(model,pos - 2);
                    }

                });


                saveText.setOnClickListener(click -> {
                    dialog.dismiss();

                    int pos = getAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    if (saveClickListener != null) {
                        saveClickListener.onSaveClick(model, pos - 2);
                    }

                    if (model.getIsSaved() == 1) {
                        model.setIsSaved(0);
                        model.setSavedCount(Math.max(0, model.getSavedCount() - 1));
                    } else {
                        model.setIsSaved(1);
                        model.setSavedCount(model.getSavedCount() + 1);
                    }

                    adapterRef.notifyItemChanged(pos);
                });
                saveRow.setOnClickListener(click -> {
                    dialog.dismiss();

                    int pos = getAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    if (saveClickListener != null) {
                        saveClickListener.onSaveClick(model, pos - 2);
                    }

                    if (model.getIsSaved() == 1) {
                        model.setIsSaved(0);
                        model.setSavedCount(Math.max(0, model.getSavedCount() - 1));
                    } else {
                        model.setIsSaved(1);
                        model.setSavedCount(model.getSavedCount() + 1);
                    }

                    adapterRef.notifyItemChanged(pos);
                });


                dialog.setContentView(view);

                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                }

                dialog.show();
            });



            // Save Click
            save.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;

                if (model.getIsSaved() == 1) {
                    model.setIsSaved(0);
                    model.setSavedCount(Math.max(0, model.getSavedCount() - 1));
                } else {
                    model.setIsSaved(1);
                    model.setSavedCount(model.getSavedCount() + 1);
                }

                adapterRef.notifyItemChanged(pos);

                if (saveClickListener != null) {
                    saveClickListener.onSaveClick(model, pos - 2);
                }
            });

            // Like Click (Single Trigger Safe)
            likeIcon.setOnClickListener(v -> toggleLike(model, likeListener, adapterRef));

            // Comment Click
            comment.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && commentClickListener != null) {
                    commentClickListener.onCommentClick(model, pos - 2);
                }
            });

            commentIcon.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION && commentClickListener != null) {
                    commentClickListener.onCommentClick(model, pos - 2);
                }
            });

            profilePic.setOnClickListener(v -> {

                if (profileClickListener != null) {
                    profileClickListener.onProfileClick(model.getUserId());
                }

            });


            name.setOnClickListener(v -> {

                if (profileClickListener != null) {
                    profileClickListener.onProfileClick(model.getUserId());
                }

            });

            // Load Avatar
            String avatar = model.getAvatarUrl();
            if (avatar != null && !avatar.startsWith("http")) {
                avatar = ApiConstants.IMAGE_BASE_URL + avatar;
            }

            Glide.with(itemView.getContext())
                    .load(avatar)
                    .circleCrop()
                    .placeholder(R.drawable.logo)
                    .into(profilePic);

            List<MediaData> mediaList = model.getMediaUrl();
            List<MediaData> finalMedia = new ArrayList<>();

            if (mediaList != null) {

                for (MediaData m : mediaList) {

                    if (m == null || m.getUrl() == null) continue;

                    String fullUrl = m.getUrl();

                    if (!fullUrl.startsWith("http")) {
                        fullUrl = ApiConstants.IMAGE_BASE_URL + fullUrl;
                    }

                    m.setUrl(fullUrl);

                    if (m.getThumbnail() != null && !m.getThumbnail().startsWith("http")) {
                        m.setThumbnail(ApiConstants.IMAGE_BASE_URL + m.getThumbnail());
                    }

                    finalMedia.add(m);
                }
            }

            if (mediaAdapter == null) {
                mediaAdapter = new PostImageAdapter(finalMedia);
                viewPager.setAdapter(mediaAdapter);
            } else {
                mediaAdapter.updateList(finalMedia);
            }


            mediaAdapter.setOnMediaClickListener((url, isVideo) -> {

                Context context = itemView.getContext();

                if (mediaAdapter != null) {
                    mediaAdapter.releaseAllPlayers();
                }

                Intent intent = new Intent(context, FullScreenMediaActivity.class);
                intent.putExtra("mediaUrl", url);
                intent.putExtra("isVideo", isVideo);

                context.startActivity(intent);
            });

            viewPager.setOffscreenPageLimit(Math.max(1, finalMedia.size()));


            if (finalMedia.size() > 1) {
                indicator.setViewPager(viewPager);
                indicator.setVisibility(View.VISIBLE);
            } else {
                indicator.setVisibility(View.GONE);
            }

            // ViewPager Recycler
            if (vpRecycler == null) {
                vpRecycler = (RecyclerView) viewPager.getChildAt(0);

                vpRecycler.setOnTouchListener((v, event) -> {
                    gestureDetector.onTouchEvent(event);
                    return false;
                });
            }


            viewPager.setOffscreenPageLimit(Math.max(1, finalMedia.size()));

            int savedPage = 0;
            if (model.getId() != null && pagerState.containsKey(model.getId())) {
                savedPage = pagerState.get(model.getId());
            }

            if (savedPage >= finalMedia.size()) savedPage = 0;

            viewPager.setCurrentItem(savedPage, false);


            if (pageChangeCallback != null) {
                viewPager.unregisterOnPageChangeCallback(pageChangeCallback);
            }

            pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int pagePosition) {
                    super.onPageSelected(pagePosition);

                    if (model.getId() != null) {
                        pagerState.put(model.getId(), pagePosition);
                    }

                    int adapterPos = getAdapterPosition();
                    if (adapterPos == RecyclerView.NO_POSITION) return;

                    int postPos = adapterPos - 2;

                    if (currentlyPlayingPost == postPos) {
                        RecyclerView vpRecycler = (RecyclerView) viewPager.getChildAt(0);
                        if (vpRecycler != null && mediaAdapter != null) {
                            mediaAdapter.playVideoAt(pagePosition, vpRecycler);
                            currentlyPlayingMedia = pagePosition;
                        }
                    }
                }
            };

            viewPager.registerOnPageChangeCallback(pageChangeCallback);


            gestureDetector = new GestureDetector(itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {

                        @Override
                        public boolean onSingleTapConfirmed(MotionEvent e) {

                            itemView.postDelayed(() -> {

                                int currentItem = viewPager.getCurrentItem();

                                if (mediaAdapter != null && currentItem < mediaAdapter.getItemCount()) {

                                    MediaData media = mediaAdapter.getMediaList().get(currentItem);

                                    if (media != null && media.getUrl() != null) {

                                        boolean isVideo = "video".equalsIgnoreCase(media.getType());

                                        Context context = itemView.getContext();

                                        Intent intent = new Intent(context, FullScreenMediaActivity.class);
                                        intent.putExtra("mediaUrl", media.getUrl());
                                        intent.putExtra("isVideo", isVideo);

                                        context.startActivity(intent);
                                    }
                                }

                            }, 200);

                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(MotionEvent e) {

                            if (singleTapRunnable != null) {
                                itemView.removeCallbacks(singleTapRunnable);
                            }

                            toggleLike(model, likeListener, adapterRef);
                            showBigLikeAnimation();

                            return true;
                        }
                    });
        }

        private void showBigLikeAnimation() {

            bigLike.setVisibility(View.VISIBLE);
            bigLike.setAlpha(1f);
            bigLike.setScaleX(1f);
            bigLike.setScaleY(1f);

            bigLike.animate().cancel();

            bigLike.postDelayed(() -> {
                bigLike.animate()
                        .alpha(0f)
                        .setDuration(400)
                        .withEndAction(() -> bigLike.setVisibility(View.GONE))
                        .start();
            }, 2000);
        }


        private void toggleLike(feedData model, OnLikeClickListener likeListener, HomeAdapter adapterRef) {

            int pos = getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            int postId = model.getId();

            // HARD BLOCK
            if (adapterRef.likeInProgressSet.contains(postId)) {
                return;
            }

            adapterRef.likeInProgressSet.add(postId);

            likeIcon.setEnabled(false);
            if (vpRecycler != null) vpRecycler.setEnabled(false);


            if (model.getIsLiked() == 1) {
                model.setIsLiked(0);
                model.setLikesCount(Math.max(0, model.getLikesCount() - 1));
            } else {
                model.setIsLiked(1);
                model.setLikesCount(model.getLikesCount() + 1);
            }


            like.setText(String.valueOf(model.getLikesCount()));
//            likeIcon.setImageResource(model.getIsLiked() == 1 ? R.drawable.red_like : R.drawable.heart_like);
//            likeIcon.setColorFilter(null);

            if (model.getIsLiked() == 1) {
                likeIcon.setImageResource(R.drawable.red_like);
                likeIcon.setColorFilter(null);
            } else {
                likeIcon.setImageResource(R.drawable.black_like);
                likeIcon.setColorFilter(
                        ContextCompat.getColor(itemView.getContext(), R.color.auth_text_primary)
                );
            }

            if (likeListener != null) {
                likeListener.onLikeClick(model, pos - 2);
            }


            itemView.postDelayed(() -> {
                adapterRef.likeInProgressSet.remove(postId);

                likeIcon.setEnabled(true);
                if (vpRecycler != null) vpRecycler.setEnabled(true);

            }, 1500);
        }

    }


    public void stopAllVideos(RecyclerView recyclerView) {

        if (recyclerView == null) return;

        for (int i = 0; i < recyclerView.getChildCount(); i++) {

            View child = recyclerView.getChildAt(i);

            RecyclerView.ViewHolder vh =
                    recyclerView.getChildViewHolder(child);

            if (vh instanceof PostVH) {

                PostVH postVH = (PostVH) vh;

                if (postVH.mediaAdapter != null) {

                    // stop current playing video
                    postVH.mediaAdapter.stopCurrentVideo();

                    // IMPORTANT
                    postVH.mediaAdapter.releaseAllPlayers();
                }

                // detach adapter from ViewPager
//                if (postVH.viewPager != null) {
//                    postVH.viewPager.setAdapter(null);
//                }
            }
        }

        currentlyPlayingPost = -1;
        currentlyPlayingMedia = -1;
    }



//    public void stopAllVideos(RecyclerView recyclerView) {
//
//        if (recyclerView == null) return;
//
//        for (int i = 0; i < recyclerView.getChildCount(); i++) {
//
//            View child = recyclerView.getChildAt(i);
//            RecyclerView.ViewHolder vh = recyclerView.getChildViewHolder(child);
//
//            if (vh instanceof PostVH) {
//                PostVH postVH = (PostVH) vh;
//
//                if (postVH.mediaAdapter != null) {
//                    postVH.mediaAdapter.stopCurrentVideo();
//                }
//            }
//        }
//
//        currentlyPlayingPost = -1;
//        currentlyPlayingMedia = -1;
//
//    }


    public void playVideoAt(int postPosition, RecyclerView recyclerView) {

        if (postPosition < 0 || postPosition >= postList.size()) return;

        if (currentlyPlayingPost == postPosition) return;

        stopCurrentVideo(recyclerView);

        currentlyPlayingPost = postPosition;

        int adapterPosition = postPosition + 2;

        RecyclerView.ViewHolder vh =
                recyclerView.findViewHolderForAdapterPosition(adapterPosition);

        if (!(vh instanceof PostVH)) return;

        PostVH postVH = (PostVH) vh;

        int currentMediaPos = postVH.viewPager.getCurrentItem();
        currentlyPlayingMedia = currentMediaPos;

        RecyclerView vpRecycler = (RecyclerView) postVH.viewPager.getChildAt(0);



        if (postVH.mediaAdapter != null && vpRecycler != null) {
            postVH.mediaAdapter.playVideoAt(currentMediaPos, vpRecycler);
        }
    }


    public void stopCurrentVideo(RecyclerView recyclerView) {

        if (currentlyPlayingPost == -1) return;

        int adapterPos = currentlyPlayingPost + 2;

        RecyclerView.ViewHolder vh =
                recyclerView.findViewHolderForAdapterPosition(adapterPos);

        if (vh instanceof PostVH) {
            PostVH postVH = (PostVH) vh;

            if (postVH.mediaAdapter != null) {
                postVH.mediaAdapter.stopCurrentVideo();
            }
        }

        currentlyPlayingPost = -1;
        currentlyPlayingMedia = -1;
    }


}
