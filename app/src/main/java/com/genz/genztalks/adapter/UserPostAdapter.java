package com.genz.genztalks.adapter;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.content.Context;
import android.content.Intent;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.activities.search.searchActivity;
import com.genz.genztalks.helper.FullScreenMediaActivity;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.feedData;
import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.utils.ExoPlayerManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import me.relex.circleindicator.CircleIndicator3;
public class UserPostAdapter extends RecyclerView.Adapter<UserPostAdapter.postVH> {

    private final List<postData> list = new ArrayList<>();

    private OnCommentClickListener commentListener;

    private OnShareClickListener shareClickListener;

    private final java.util.HashMap<Integer, Integer> pagerState = new java.util.HashMap<>();


    private final HashSet<Integer> likeInProgressSet = new HashSet<>();
    private final HashSet<Integer> saveInProgressSet = new HashSet<>();

    private final OnSaveClickListener saveListener;

    private int currentlyPlayingPost = -1;
    private int currentlyPlayingMedia = -1;


    private profileData profile;

    private OnLikeClickListener likeListener;


    public interface OnSaveClickListener {
        void onSaveClick(postData model, int position);
    }

    public interface OnShareClickListener {
        void onShareClick(postData model, int position);
    }


    public void setProfile(profileData profileData) {
        this.profile = profileData;
        notifyDataSetChanged();
    }

    public void setPostList(List<postData> newList) {
        list.clear();
        if (newList != null) list.addAll(newList);
        notifyDataSetChanged();
    }

    public interface OnLikeClickListener {
        void onLikeClick(postData model, int position);
    }

    public interface OnCommentClickListener {
        void onCommentClick(postData model, int position);
    }


    public void setOnCommentClickListener(OnCommentClickListener listener) {
        this.commentListener = listener;
    }

    public UserPostAdapter(OnLikeClickListener likeListener,
                           OnCommentClickListener commentClickListener,
                           OnSaveClickListener saveListener,
                           OnShareClickListener shareClickListener) {

        this.likeListener = likeListener;
        this.commentListener = commentClickListener;
        this.shareClickListener = shareClickListener;
        this.saveListener = saveListener;
    }


    @NonNull
    @Override
    public postVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_posts, parent, false);
        return new postVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull postVH vh, int position) {

        postData post = list.get(position);
        if (post == null) return;


        vh.name.setText(post.getFullName());
        vh.captionName.setText(post.getFullName());
        vh.active.setText(getTimeAgo(post.getCreatedAt()));
        vh.description.setText(post.getCaption());

        if (post.getCaption() == null || post.getCaption().trim().isEmpty()) {
            vh.captionName.setVisibility(View.GONE);
            vh.description.setVisibility(View.GONE);
        } else {
            vh.captionName.setVisibility(View.VISIBLE);
            vh.description.setVisibility(View.VISIBLE);
        }



        vh.like.setText(String.valueOf(post.getLikesCount()));
        vh.comment.setText(String.valueOf(post.getCommentsCount()));
        vh.share.setText(String.valueOf(post.getSharesCount()));
        vh.saveText.setText(String.valueOf(post.getSavedCount()));

        vh.likeIcon.setImageResource(
                post.getIsLiked() != null && post.getIsLiked() == 1
                        ? R.drawable.red_like
                        : R.drawable.heart_like
        );

        vh.clickCmnt.setOnClickListener(v -> {
            int pos = vh.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && commentListener != null) {
                commentListener.onCommentClick(post, pos);
            }
        });

        vh.saveBtn.setImageResource(
                post.getIsSaved() != null && post.getIsSaved() == 1
                        ? R.drawable.save2
                        : R.drawable.save
        );

        vh.saveBtn.setOnClickListener(v -> {

            int pos = vh.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            int postId = post.getId();

            if (saveInProgressSet.contains(postId)) return;
            saveInProgressSet.add(postId);

            vh.saveBtn.setEnabled(false);

            if (post.getIsSaved() != null && post.getIsSaved() == 1) {
                post.setIsSaved(0);
                post.setSavedCount(Math.max(0, post.getSavedCount() - 1));
            } else {
                post.setIsSaved(1);
                post.setSavedCount(post.getSavedCount() + 1);
            }

            vh.saveText.setText(String.valueOf(post.getSavedCount()));
            vh.saveBtn.setImageResource(post.getIsSaved() == 1 ? R.drawable.save2 : R.drawable.save);

            if (saveListener != null) {
                saveListener.onSaveClick(post, pos);
            }

            vh.itemView.postDelayed(() -> {
                saveInProgressSet.remove(postId);
                vh.saveBtn.setEnabled(true);
            }, 1500);
        });

        String avatarUrl = post.getAvatarUrl();
        if (avatarUrl != null && !avatarUrl.startsWith("http")) {
            avatarUrl = ApiConstants.IMAGE_BASE_URL + avatarUrl;
        }

        vh.pic.setOnClickListener(v -> {
            Intent intent = new Intent(vh.pic.getContext(), UserProfileActivity.class);
            intent.putExtra("USER_ID", post.getUserId());
            vh.pic.getContext().startActivity(intent);
        });

        vh.share.setOnClickListener(v -> {
            int pos = vh.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && shareClickListener != null) {
                shareClickListener.onShareClick(post, pos);
            }
        });

        vh.shareIcon.setOnClickListener(v -> {
            int pos = vh.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && shareClickListener != null) {
                shareClickListener.onShareClick(post, pos);
            }
        });


        Glide.with(vh.pic.getContext())
                .load(avatarUrl)
                .circleCrop()
                .placeholder(R.drawable.logo)
                .into(vh.pic);

        vh.clickLike.setOnClickListener(v -> toggleLike(post, vh));
        vh.likeIcon.setOnClickListener(v -> toggleLike(post, vh));


        List<MediaData> mediaList = post.getMediaUrl();

        if (mediaList == null || mediaList.isEmpty()) {
            vh.postViewPager.setAdapter(null);
            vh.dotsIndicator.setVisibility(View.GONE);
            return;
        }


        for (MediaData media : mediaList) {

            if (media.getUrl() != null && !media.getUrl().startsWith("http")) {
                media.setUrl(ApiConstants.IMAGE_BASE_URL + media.getUrl());
            }

            if (media.getThumbnail() != null && !media.getThumbnail().startsWith("http")) {
                media.setThumbnail(ApiConstants.IMAGE_BASE_URL + media.getThumbnail());
            }
        }

        if (vh.mediaAdapter == null) {
            vh.mediaAdapter = new PostImageAdapter(mediaList);
            vh.postViewPager.setAdapter(vh.mediaAdapter);
        } else {
            vh.mediaAdapter.updateList(mediaList);
        }


        vh.mediaAdapter.setOnMediaClickListener((url, isVideo) -> {

            Context context = vh.itemView.getContext();

            if (vh.mediaAdapter != null) {
                vh.mediaAdapter.releaseAllPlayers();
            }

            Intent intent = new Intent(context, FullScreenMediaActivity.class);
            intent.putExtra("mediaUrl", url);
            intent.putExtra("isVideo", isVideo);

            context.startActivity(intent);
        });

        vh.postViewPager.setOffscreenPageLimit(Math.max(1, mediaList.size()));


        int savedPage = 0;
        if (post.getId() != null && pagerState.containsKey(post.getId())) {
            savedPage = pagerState.get(post.getId());
        }

        if (savedPage >= mediaList.size()) {
            savedPage = 0;
        }

        vh.postViewPager.setCurrentItem(savedPage, false);


        if (vh.pageChangeCallback != null) {
            vh.postViewPager.unregisterOnPageChangeCallback(vh.pageChangeCallback);
        }


        vh.pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int pagePosition) {
                super.onPageSelected(pagePosition);

                if (post.getId() != null) {
                    pagerState.put(post.getId(), pagePosition);
                }

                int adapterPos = vh.getAdapterPosition();
                if (adapterPos == RecyclerView.NO_POSITION) return;

                if (currentlyPlayingPost == adapterPos) {
                    RecyclerView vpRecycler = (RecyclerView) vh.postViewPager.getChildAt(0);
                    if (vpRecycler != null && vh.mediaAdapter != null) {
                        vh.mediaAdapter.playVideoAt(pagePosition, vpRecycler);
                        currentlyPlayingMedia = pagePosition;
                    }
                }
            }
        };

        vh.postViewPager.registerOnPageChangeCallback(vh.pageChangeCallback);


        vh.gestureDetector = new GestureDetector(vh.itemView.getContext(),
                new GestureDetector.SimpleOnGestureListener() {

                    @Override
                    public boolean onSingleTapConfirmed(MotionEvent e) {

                        int currentItem = vh.postViewPager.getCurrentItem();

                        if (vh.mediaAdapter != null &&
                                currentItem < vh.mediaAdapter.getItemCount()) {

                            MediaData media =
                                    vh.mediaAdapter.getMediaList().get(currentItem);

                            if (media != null && media.getUrl() != null) {

                                boolean isVideo = "video".equalsIgnoreCase(media.getType());

                                Context context = vh.itemView.getContext();


                                vh.mediaAdapter.releaseAllPlayers();

                                Intent intent = new Intent(context, FullScreenMediaActivity.class);
                                intent.putExtra("mediaUrl", media.getUrl());
                                intent.putExtra("isVideo", isVideo);

                                context.startActivity(intent);
                            }
                        }

                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(MotionEvent e) {

                        toggleLike(post, vh);
                        showBigLikeAnimation(vh);

                        return true;
                    }
                });


        RecyclerView vpRecycler = (RecyclerView) vh.postViewPager.getChildAt(0);

        if (vpRecycler != null) {
            vpRecycler.setOnTouchListener((v, event) -> {
                if (vh.gestureDetector != null) {
                    vh.gestureDetector.onTouchEvent(event);
                }
                return false;
            });

            vh.vpRecycler = vpRecycler;
        }


        if (mediaList.size() > 1) {
            vh.dotsIndicator.setViewPager(vh.postViewPager);
            vh.dotsIndicator.setVisibility(View.VISIBLE);
        } else {
            vh.dotsIndicator.setVisibility(View.GONE);
        }


        vh.dots2.setOnClickListener(v -> {

            Context context = v.getContext();
            BottomSheetDialog dialog = new BottomSheetDialog(context);
            View view = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_layout2, null);
            dialog.setContentView(view);

            TextView saveText = view.findViewById(R.id.Save);
            ImageView saveIcon = view.findViewById(R.id.SavePost);

            LinearLayout report = view.findViewById(R.id.reportRow);
            LinearLayout delete = view.findViewById(R.id.deleteRow);

            report.setVisibility(View.GONE);
            delete.setVisibility(View.GONE);


            if (post.getIsSaved() != null && post.getIsSaved() == 1) {
                saveText.setText("Unsave");
                saveIcon.setImageResource(R.drawable.save2);
            } else {
                saveText.setText("Save");
                saveIcon.setImageResource(R.drawable.save);
            }


            saveText.setOnClickListener(click -> {
                dialog.dismiss();

                int pos = vh.getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;

                if (saveListener != null) {
                    saveListener.onSaveClick(post, pos);
                }
            });



            dialog.show();
        });



    }


    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull postVH holder) {
        super.onViewDetachedFromWindow(holder);

        if (holder.mediaAdapter != null) {
            holder.mediaAdapter.stopCurrentVideo();
        }
    }


    @Override
    public void onViewRecycled(@NonNull postVH holder) {
        super.onViewRecycled(holder);

        if (holder.mediaAdapter != null) {
            holder.mediaAdapter.stopCurrentVideo();
        }

        if (holder.pageChangeCallback != null) {
            holder.postViewPager.unregisterOnPageChangeCallback(holder.pageChangeCallback);
            holder.pageChangeCallback = null;
        }
    }


    static class postVH extends RecyclerView.ViewHolder {
        ImageView pic, dots2, likeIcon,saveBtn, bigLike,shareIcon;
        TextView name, active, description, like, comment, share,captionName,saveText;
        ViewPager2 postViewPager;
        CircleIndicator3 dotsIndicator;

        RecyclerView vpRecycler;
        GestureDetector gestureDetector;
        boolean listenerAttached = false;
        long lastDoubleTapTime = 0;

        PostImageAdapter mediaAdapter;
        ConstraintLayout clickLike, clickCmnt, clickShare;

        ViewPager2.OnPageChangeCallback pageChangeCallback;

        public postVH(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.postName);
            captionName = itemView.findViewById(R.id.captionName);
            active = itemView.findViewById(R.id.postActive);
            pic = itemView.findViewById(R.id.postRes);
            description = itemView.findViewById(R.id.postDescription);
            dots2 = itemView.findViewById(R.id.dots2);
            likeIcon = itemView.findViewById(R.id.likeBtn);
            like = itemView.findViewById(R.id.likeText);
            comment = itemView.findViewById(R.id.commentText);
            share = itemView.findViewById(R.id.shareText);
            shareIcon = itemView.findViewById(R.id.shareBtn);
            postViewPager = itemView.findViewById(R.id.postViewPager);
            dotsIndicator = itemView.findViewById(R.id.dotsIndicator);
            clickCmnt = itemView.findViewById(R.id.ClickCmnt);
            clickLike = itemView.findViewById(R.id.ClickLike);
            clickShare = itemView.findViewById(R.id.ClickShare);
            saveBtn = itemView.findViewById(R.id.saveBtn);
            saveText = itemView.findViewById(R.id.saveText);
            bigLike = itemView.findViewById(R.id.bigLike);

        }
    }


    private void toggleLike(postData model, postVH vh) {

        if (!vh.likeIcon.isEnabled()) return;

        int pos = vh.getAdapterPosition();
        if (pos == RecyclerView.NO_POSITION) return;

        int postId = model.getId();

        if (likeInProgressSet.contains(postId)) return;
        likeInProgressSet.add(postId);

        vh.likeIcon.setEnabled(false);

        if (model.getIsLiked() != null && model.getIsLiked() == 1) {
            model.setIsLiked(0);
            model.setLikesCount(Math.max(0, model.getLikesCount() - 1));
        } else {
            model.setIsLiked(1);
            model.setLikesCount(model.getLikesCount() + 1);
        }

        vh.like.setText(String.valueOf(model.getLikesCount()));
        vh.likeIcon.setImageResource(model.getIsLiked() == 1 ? R.drawable.red_like : R.drawable.black_like);

        if (likeListener != null) {
            likeListener.onLikeClick(model, pos);
        }

        vh.itemView.postDelayed(() -> {
            likeInProgressSet.remove(postId);
            vh.likeIcon.setEnabled(true);
        }, 1500);
    }

    private void showBigLikeAnimation(postVH vh) {

        vh.bigLike.setVisibility(View.VISIBLE);
        vh.bigLike.setAlpha(1f);
        vh.bigLike.setScaleX(1f);
        vh.bigLike.setScaleY(1f);

        vh.bigLike.animate().cancel();

        vh.bigLike.postDelayed(() -> {
            vh.bigLike.animate()
                    .alpha(0f)
                    .setDuration(400)
                    .withEndAction(() -> vh.bigLike.setVisibility(View.GONE))
                    .start();
        }, 2000);
    }


    public void playVideoAt(int postPosition, RecyclerView recyclerView) {

        if (postPosition < 0 || postPosition >= list.size()) return;

        if (currentlyPlayingPost == postPosition) return;

        stopCurrentVideo(recyclerView);

        currentlyPlayingPost = postPosition;

        RecyclerView.ViewHolder vh =
                recyclerView.findViewHolderForAdapterPosition(postPosition);

        if (!(vh instanceof postVH)) return;

        postVH postVH = (postVH) vh;

        int currentMediaPos = postVH.postViewPager.getCurrentItem();
        currentlyPlayingMedia = currentMediaPos;

        RecyclerView vpRecycler = (RecyclerView) postVH.postViewPager.getChildAt(0);

        if (postVH.mediaAdapter != null) {
            postVH.mediaAdapter.playVideoAt(currentMediaPos, vpRecycler);
        }
    }




    public void stopCurrentVideo(RecyclerView recyclerView) {

        if (currentlyPlayingPost == -1) return;

        RecyclerView.ViewHolder vh =
                recyclerView.findViewHolderForAdapterPosition(currentlyPlayingPost);

        if (vh instanceof postVH) {

            postVH postVH = (postVH) vh;

            if (postVH.mediaAdapter != null) {
                postVH.mediaAdapter.stopCurrentVideo();
            }
        }

        currentlyPlayingPost = -1;
        currentlyPlayingMedia = -1;
    }


    private List<String> parseMediaUrls(String mediaUrl) {
        List<String> list = new ArrayList<>();
        if (mediaUrl == null || mediaUrl.trim().isEmpty()) return list;

        mediaUrl = mediaUrl.replace("[", "")
                .replace("]", "")
                .replace("\"", "");

        String separator;
        if (mediaUrl.contains(",")) {
            separator = ",";
        } else if (mediaUrl.contains("|")) {
            separator = "\\|";
        } else {
            list.add(mediaUrl.trim());
            return list;
        }

        for (String url : mediaUrl.split(separator)) {
            if (!url.trim().isEmpty()) {
                list.add(url.trim());
            }
        }

        return list;
    }
}
