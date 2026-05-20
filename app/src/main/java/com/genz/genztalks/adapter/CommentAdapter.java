package com.genz.genztalks.adapter;


import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.helper.CommentItem;
import com.genz.genztalks.model.data.getCommentData;
import com.genz.genztalks.model.data.replyData;
import com.genz.genztalks.network.ApiConstants;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<CommentItem> list = new ArrayList<>();

    private Context context;
    private CommentActionListener listener;

    public void setComments(List<getCommentData> newList, boolean clearOld) {
        if (clearOld) list.clear();

        if (newList != null) {
            for (getCommentData c : newList) {
                list.add(new CommentItem(c));
            }
        }

        notifyDataSetChanged();
    }

    public CommentItem getItem(int position) {
        if (position >= 0 && position < list.size()) {
            return list.get(position);
        }
        return null;
    }


    public void addSingleReply(int position, replyData reply) {

        int insertPos = position + 1;

        list.add(insertPos, new CommentItem(reply));

        notifyItemInserted(insertPos);
    }


    public CommentItem findCommentById(Integer id) {
        for (CommentItem item : list) {
            if (item.type == CommentItem.TYPE_COMMENT &&
                    item.comment != null &&
                    id.equals(item.comment.getId())) {
                return item;
            }
        }
        return null;
    }

    public int getPositionByCommentId(Integer id) {
        for (int i = 0; i < list.size(); i++) {
            CommentItem item = list.get(i);
            if (item.type == CommentItem.TYPE_COMMENT &&
                    item.comment != null &&
                    id.equals(item.comment.getId())) {
                return i;
            }
        }
        return -1;
    }

    public void setRepliesToCommentById(Integer commentId, List<replyData> replies) {

        for (int i = 0; i < list.size(); i++) {

            CommentItem item = list.get(i);

            if (item.type == CommentItem.TYPE_COMMENT &&
                    item.comment != null &&
                    commentId.equals(item.comment.getId())) {

                item.replies = replies;
                notifyItemChanged(i);
                break;
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        return list.get(position).type;
    }

    public interface CommentActionListener {
        void onLikeClick(int position, Object model);
        void onReplyClick(int position, Object model);
        void onViewRepliesClick(int position);
    }


    public CommentAdapter(Context context, CommentActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void clear() {
        list.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        if (viewType == CommentItem.TYPE_COMMENT) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_comment, parent, false);
            return new CommentVH(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_reply, parent, false);
            return new ReplyVH(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        CommentItem item = list.get(position);

        if (item.type == CommentItem.TYPE_COMMENT) {

            getCommentData model = item.comment;
            CommentVH h = (CommentVH) holder;

            h.name.setText(model.getFullName());
            h.comment.setText(model.getContent());
            h.time.setText(getTimeAgo(model.getCreatedAt()));
            h.likeCount.setText(String.valueOf(model.getLikesCount()));

            boolean isLiked = model.getIsLiked() != null && model.getIsLiked() == 1;

            h.like.setImageResource(
                    isLiked ? R.drawable.red_like : R.drawable.heart_like
            );

            h.like.setOnClickListener(v -> {
                if (listener != null) listener.onLikeClick(position, model);
            });

            // Reply click → ONLY reply mode
            h.reply.setOnClickListener(v -> {
                if (listener != null) listener.onReplyClick(position, model);
            });


            if (item.replies != null && !item.replies.isEmpty()) {

                h.view.setVisibility(View.VISIBLE);

                h.view.setText(
                        item.isExpanded
                                ? "Hide replies"
                                : "View replies (" + item.replies.size() + ")"
                );

                h.view.setOnClickListener(v -> {
                    if (listener != null) listener.onViewRepliesClick(position);
                });

            } else {
                h.view.setVisibility(View.GONE);
            }

            String avatar = model.getAvatarUrl();
            if (avatar != null && !avatar.startsWith("http")) {
                avatar = ApiConstants.IMAGE_BASE_URL + avatar;
            }

            Glide.with(h.itemView.getContext())
                    .load(avatar)
                    .circleCrop()
                    .placeholder(R.drawable.logo)
                    .into(h.profile);

        } else {

            replyData model = item.reply;
            ReplyVH h = (ReplyVH) holder;


            String avatar = model.getAvatarUrl();
            if (avatar != null && !avatar.startsWith("http")) {
                avatar = ApiConstants.IMAGE_BASE_URL + avatar;
            }

            Glide.with(h.itemView.getContext())
                    .load(avatar)
                    .circleCrop()
                    .placeholder(R.drawable.logo)
                    .into(h.profile);

            h.replyText.setText(model.getContent());
            h.name.setText(model.getFullName());


            int count = model.getLikesCount() != null ? model.getLikesCount() : 0;
            h.likeCount.setText(String.valueOf(count));

            boolean isLiked = model.isLiked();

            h.like.setImageResource(
                    isLiked ? R.drawable.red_like : R.drawable.heart_like
            );

            h.like.setOnClickListener(v -> {
                if (listener != null) listener.onLikeClick(position, model);
            });

            h.reply.setOnClickListener(v -> {
                if (item.replies != null && !item.replies.isEmpty()) {
                    if (listener != null) listener.onReplyClick(position, model);
                } else {
                    if (listener != null) listener.onReplyClick(position, model);
                }
            });

            ViewGroup.LayoutParams lp = h.itemView.getLayoutParams();

            if (lp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) lp;
                params.leftMargin = 80;
                h.itemView.setLayoutParams(params);
            }
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class CommentVH extends RecyclerView.ViewHolder {

        ImageView profile, like;
        TextView name, comment, time, reply, likeCount,view;

        public CommentVH(@NonNull View itemView) {
            super(itemView);

            profile = itemView.findViewById(R.id.commentUserImg);
            name = itemView.findViewById(R.id.commentUserName);
            comment = itemView.findViewById(R.id.commentText);
            time = itemView.findViewById(R.id.commentTime);
            reply = itemView.findViewById(R.id.commentReply);
            like = itemView.findViewById(R.id.commentLike);
            likeCount = itemView.findViewById(R.id.commentLikeCount);
            view = itemView.findViewById(R.id.viewReply);
        }
    }

    static class ReplyVH extends RecyclerView.ViewHolder {

        TextView replyText, likeCount,reply,time,name,view;
        ImageView profile, like;

        public ReplyVH(@NonNull View itemView) {
            super(itemView);
            profile = itemView.findViewById(R.id.replyUserImg);
            replyText = itemView.findViewById(R.id.replyText);
            like = itemView.findViewById(R.id.replyLike);
            likeCount = itemView.findViewById(R.id.replyLikeCount);
            name = itemView.findViewById(R.id.replyUserName);
            time = itemView.findViewById(R.id.replyTime);
            reply = itemView.findViewById(R.id.Reply);
            view = itemView.findViewById(R.id.viewReply);

        }
    }


    public void addReplies(int position, List<replyData> replies) {

        int insertPos = position + 1;

        for (replyData r : replies) {
            list.add(insertPos, new CommentItem(r));
            insertPos++;
        }

        notifyItemRangeInserted(position + 1, replies.size());
    }


    public void updateLike(int position, boolean isLiked) {

        CommentItem item = list.get(position);

        if (item.type == CommentItem.TYPE_COMMENT) {

            getCommentData model = item.comment;

            model.setIsLiked(isLiked ? 1 : 0);

            int count = model.getLikesCount() != null ? model.getLikesCount() : 0;

            if (isLiked) {
                model.setLikesCount(count + 1);
            } else {
                model.setLikesCount(Math.max(0, count - 1));
            }

        } else {

            replyData model = item.reply;

            model.setLiked(isLiked);

            int count = model.getLikesCount() != null ? model.getLikesCount() : 0;

            if (isLiked) {
                model.setLikesCount(count + 1);
            } else {
                model.setLikesCount(Math.max(0, count - 1));
            }
        }

        notifyItemChanged(position);
    }


    public void toggleReplies(int position) {

        CommentItem item = list.get(position);

        if (item.type != CommentItem.TYPE_COMMENT || item.replies == null) return;

        if (item.isExpanded) {

            int count = item.replies.size();

            for (int i = 0; i < count; i++) {
                list.remove(position + 1);
            }

            item.isExpanded = false;
            notifyItemRangeRemoved(position + 1, count);

        } else {

            int insertPos = position + 1;

            for (replyData r : item.replies) {
                list.add(insertPos, new CommentItem(r));
                insertPos++;
            }

            item.isExpanded = true;
            notifyItemRangeInserted(position + 1, item.replies.size());
        }

        notifyItemChanged(position);
    }


}
