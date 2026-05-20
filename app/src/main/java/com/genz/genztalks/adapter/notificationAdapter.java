package com.genz.genztalks.adapter;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.post.MyPostActivity;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.activities.story.UserStoryActivity;
import com.genz.genztalks.model.data.notificationData;
import com.genz.genztalks.model.data.waitlistData;
import com.genz.genztalks.network.ApiConstants;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class notificationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_INTERACTION = 1;
    private static final int TYPE_CONNECTION = 2;

    private NotificationDeleteListener deleteListener;
    private final List<notificationData> notiList;
    private final OnFollowClickListener listener;


    public interface OnFollowClickListener {
        void onFollowClick(int userId, int position);
        void onFollowAcceptClick(int followId, int position);
        void onNotifyClick(int userId, int position);

    }


    public notificationAdapter(List<notificationData> list, OnFollowClickListener listener) {
        this.notiList = list;
        this.listener = listener;
    }

    public interface NotificationDeleteListener {
        void onDeleteNotification(int id, int position);
    }

    public void setNotificationDeleteListener(NotificationDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void deleteNotification(int position) {
        if (deleteListener != null) {
            int notificationId = notiList.get(position).getId();
            deleteListener.onDeleteNotification(notificationId, position);


            notiList.remove(position);
            notifyItemRemoved(position);
        }
    }




    @Override
    public int getItemViewType(int position) {
        notificationData data = notiList.get(position);

        String type = data.getType();

        if (type != null &&
                (type.equalsIgnoreCase("like")
                        || type.equalsIgnoreCase("comment")
                        || type.equalsIgnoreCase("share")
                        || type.equalsIgnoreCase("comment_like")
                        || type.equalsIgnoreCase("comment_reply"))) {
            return TYPE_INTERACTION;
        }

        return TYPE_CONNECTION;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        if (viewType == TYPE_INTERACTION) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.noti_recycler, parent, false);
            return new InteractionVH(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.noti_connection, parent, false);
            return new ConnectionVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

        notificationData model = notiList.get(position);

        if (holder instanceof InteractionVH) {
            ((InteractionVH) holder).bind(model);
        } else if (holder instanceof ConnectionVH) {
            ((ConnectionVH) holder).bind(model, listener, position);
        }
    }

    @Override
    public int getItemCount() {
        return notiList == null ? 0 : notiList.size();
    }


    static class InteractionVH extends RecyclerView.ViewHolder {

        ImageView pic, postMediaImg;
        TextView title, date, name;
        CardView postMediaCard;

        MaterialCardView  notiCard;

        InteractionVH(@NonNull View itemView) {
            super(itemView);

            pic = itemView.findViewById(R.id.notiRes);
            postMediaImg = itemView.findViewById(R.id.postMediaImg);
            title = itemView.findViewById(R.id.notiTitle);
            date = itemView.findViewById(R.id.notiDate);
            name = itemView.findViewById(R.id.notiName);
            postMediaCard = itemView.findViewById(R.id.postMediaCard);
            notiCard = itemView.findViewById(R.id.notiCard);
        }

        void bind(notificationData data) {

            name.setText(data.getDisplayName());
            date.setText(getTimeAgo(data.getCreatedAt()));

            pic.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), UserProfileActivity.class);
                intent.putExtra("USER_ID", data.getDisplayUserId());
                itemView.getContext().startActivity(intent);
            });



            String type = data.getType();

            if (type != null) {
                if (type.equalsIgnoreCase("like")) {
                    title.setText("liked your post");
                } else if (type.equalsIgnoreCase("comment")) {
                    title.setText("commented on your post");
                } else if (type.equalsIgnoreCase("share")) {
                    title.setText("shared your post");
                }
                else if (type.equalsIgnoreCase("comment_like")) {
                    title.setText("Like your Comment");
                }
                else if (type.equalsIgnoreCase("comment_reply")) {
                    title.setText("Reply your Comment");
                }else {
                    title.setText("interaction");
                }
            }

            String avatarUrl = data.getDisplayAvatar();
            if (avatarUrl != null && !avatarUrl.startsWith("http")) {
                avatarUrl = ApiConstants.IMAGE_BASE_URL + avatarUrl;
            }

            Glide.with(pic.getContext())
                    .load(avatarUrl)
                    .placeholder(R.drawable.logo)
                    .circleCrop()
                    .into(pic);

            String postMedia = data.getPostMedia();

            if (postMedia != null && !postMedia.isEmpty() && !postMedia.equalsIgnoreCase("null")) {
                try {
                    JSONArray array = new JSONArray(postMedia);

                    if (array.length() > 0) {

                        JSONObject obj = array.getJSONObject(0);
                        String mediaUrl = obj.optString("url");

                        if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                            mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                        }

                        postMediaCard.setVisibility(View.VISIBLE);

                        Glide.with(postMediaImg.getContext())
                                .load(mediaUrl)
                                .placeholder(R.drawable.logo)
                                .into(postMediaImg);

                    } else {
                        postMediaCard.setVisibility(View.GONE);
                    }

                } catch (JSONException e) {
                    e.printStackTrace(); // optional debug
                    postMediaCard.setVisibility(View.GONE);
                }
            } else {
                postMediaCard.setVisibility(View.GONE);
            }



            postMediaCard.setOnClickListener(v -> {
                Context context = itemView.getContext();

                Intent intent = new Intent(context, MyPostActivity.class);

                intent.putExtra("POST_ID", data.getContent());

                context.startActivity(intent);
            });
        }
    }

    // ---------------- CONNECTION VIEW HOLDER ----------------
    static class ConnectionVH extends RecyclerView.ViewHolder {

        ImageView pic;
        TextView title, date, name;
        MaterialButton followbtn;

        ConnectionVH(@NonNull View itemView) {
            super(itemView);

            pic = itemView.findViewById(R.id.notiRes);
            title = itemView.findViewById(R.id.notiTitle);
            date = itemView.findViewById(R.id.notiDate);
            name = itemView.findViewById(R.id.notiName);
            followbtn = itemView.findViewById(R.id.followbtn);
        }

        void bind(notificationData data, OnFollowClickListener listener, int position) {

            name.setText(data.getDisplayName());
            date.setText(getTimeAgo(data.getCreatedAt()));

            pic.setOnClickListener(v -> {
                Intent intent = new Intent(itemView.getContext(), UserProfileActivity.class);
                intent.putExtra("USER_ID", data.getDisplayUserId());
                itemView.getContext().startActivity(intent);
            });





            String type = data.getType();

            if (type != null && type.equalsIgnoreCase("waitlist_user")) {

                String name = data.getDisplayName();
                title.setText(name + " is waiting to call with you");

                followbtn.setText("Notify");
                followbtn.setVisibility(View.VISIBLE);

            } else if (type != null && type.equalsIgnoreCase("missed_call")) {

                String senderName = data.getDisplayName();
                title.setText("Missed call from " + senderName);

                followbtn.setVisibility(View.GONE);

            } else if (type != null && type.equalsIgnoreCase("waitlist_available")) {

                String senderName = data.getDisplayName();
                title.setText(senderName + " is available now, you can call now");

                followbtn.setVisibility(View.GONE);

            } else {

                String followStatus = data.getFollowStatus();

                if (followStatus == null || followStatus.equalsIgnoreCase("null") || followStatus.isEmpty()) {

                    title.setText("follows you");
                    followbtn.setVisibility(View.VISIBLE);
                    followbtn.setText("Follow Back");
                    followbtn.setEnabled(true);

                } else if (followStatus.equalsIgnoreCase("pending")) {

                    title.setText("sent you request");
                    followbtn.setVisibility(View.VISIBLE);
                    followbtn.setText("Accept");
                    followbtn.setEnabled(true);

                } else if (followStatus.equalsIgnoreCase("accepted")) {

                    title.setText("Request accepted");
                    followbtn.setVisibility(View.VISIBLE);
                    followbtn.setText("Follow Back");

                } else if (followStatus.equalsIgnoreCase("following")) {

                    title.setText("You are both friends");
                    followbtn.setVisibility(View.GONE);

                } else {

                    title.setText("follows you");
                    followbtn.setVisibility(View.VISIBLE);
                    followbtn.setText("Follow Back");
                    followbtn.setEnabled(true);
                }
            }


            itemView.setOnClickListener(v -> {

                if (data.getType() != null &&
                        data.getType().equalsIgnoreCase("waitlist_available")) {

                    Context context = itemView.getContext();

                    Intent intent = new Intent(context, HomeActivity2.class);
                    intent.putExtra("open_gt", true);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                    context.startActivity(intent);
                }
            });

            followbtn.setOnClickListener(v -> {
                if (listener != null) {

                    String btnText = followbtn.getText().toString();

                    if ("Notify".equalsIgnoreCase(btnText)) {

                        int userId = data.getSenderId() != null ? data.getSenderId() : 0;

                        listener.onNotifyClick(userId, position);

                    } else if ("Accept".equalsIgnoreCase(btnText)) {

                        int followerId = data.getSenderId() != null ? data.getSenderId() : 0;
                        listener.onFollowAcceptClick(followerId, position);

                    } else {

                        int userId = data.getDisplayUserId();
                        listener.onFollowClick(userId, position);
                    }
                }
            });


            String avatarUrl = data.getDisplayAvatar();
            if (avatarUrl != null && !avatarUrl.startsWith("http")) {
                avatarUrl = ApiConstants.IMAGE_BASE_URL + avatarUrl;
            }

            Glide.with(pic.getContext())
                    .load(avatarUrl)
                    .placeholder(R.drawable.logo)
                    .circleCrop()
                    .into(pic);
        }
    }


    public static List<notificationData> mergeData(
            List<notificationData> notifications,
            List<waitlistData> waitlist
    ) {
        List<notificationData> finalList = new ArrayList<>();

        if (notifications != null) {
            finalList.addAll(notifications);
        }

        if (waitlist != null) {
            for (waitlistData user : waitlist) {

                notificationData data = new notificationData();

                data.setType("waitlist_user");
                data.setSenderName(user.getFullName());
                data.setSenderId(user.getUserId());
                data.setSenderAvatar(user.getAvatarUrl());
                data.setCreatedAt(user.getJoinedAt());

                finalList.add(data);
            }
        }

        return finalList;
    }
}
