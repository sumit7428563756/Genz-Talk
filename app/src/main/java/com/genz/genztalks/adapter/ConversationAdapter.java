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
import com.genz.genztalks.model.data.conversationData;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.ViewHolder> {

    Context context;
    List<conversationData> list;
    OnConversationClickListener listener;

    private ConversationDeleteListener deleteListener;

    private HashMap<Integer, Integer> conversationUnread;

    private OnConversationLongClickListener longClickListener;

    public interface OnConversationClickListener {
        void onConversationClick(conversationData data);
    }

    public interface OnConversationLongClickListener {
        void onLongClick(conversationData data, int position);
    }

    public interface ConversationDeleteListener {
        void onDeleteConversation(int partnerId, int position);
    }

    public void setConversationDeleteListener(ConversationDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void setOnConversationLongClickListener(OnConversationLongClickListener listener) {
        this.longClickListener = listener;
    }

    public void deleteConversation(int position) {

        if (deleteListener != null && position != RecyclerView.NO_POSITION) {

            int partnerId = list.get(position).getPartnerId();
            deleteListener.onDeleteConversation(partnerId, position);
        }
    }

    public ConversationAdapter(Context context, List<conversationData> list,
                               HashMap<Integer, Integer> unreadMap,
                               OnConversationClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        this.conversationUnread = unreadMap;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        Integer id = list.get(position).getPartnerId();
        return id == null ? RecyclerView.NO_ID : id;
    }

    public void updateUnread(int partnerId, int count) {
        conversationUnread.put(partnerId, count);

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getPartnerId() == partnerId) {
                notifyItemChanged(i);
                break;
            }
        }
    }

    public void updateList(List<conversationData> newList) {

        List<conversationData> pinned = new ArrayList<>();
        List<conversationData> unpinned = new ArrayList<>();

        for (conversationData data : newList) {
            if (data.getIsPinned() != null && data.getIsPinned() == 1) {
                pinned.add(data);
            } else {
                unpinned.add(data);
            }
        }

        list.clear();
        list.addAll(pinned);
        list.addAll(unpinned);

        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_conversation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        conversationData data = list.get(position);

        holder.txtName.setText(data.getFullName());

        holder.txtTime.setText(getTimeAgo(data.getLastMessageAt()));

        String messageType = data.getMessageType();
        String lastMessage = data.getLastMessage();
        int lastSenderId = data.getLastMessageSenderId() != null
                ? data.getLastMessageSenderId()
                : -1;
        int currentUserId = SharedPref.getInstance(context).getUser().getId();

        String displayMessage;

        if ("text".equalsIgnoreCase(messageType)) {
            displayMessage = lastMessage;
        } else {

            boolean isMe = lastSenderId == currentUserId;

            switch (messageType.toLowerCase()) {

                case "image":
                    displayMessage = isMe ? "You sent an image" : "Sent you an image";
                    break;

                case "video":
                    displayMessage = isMe ? "You sent a video" : "Sent you a video";
                    break;

                case "contact":
                    displayMessage = isMe ? "You sent a contact" : "Sent you a contact";
                    break;

                case "audio":
                    displayMessage = isMe ? "You sent an audio" : "Sent you an audio";
                    break;

                case "file":
                    displayMessage = isMe ? "You sent a file" : "Sent you a file";
                    break;
                case "profile_share":
                    displayMessage = isMe ? "You sent a profile" : "Sent you a profile";
                    break;
                case "post":
                    displayMessage = isMe ? "You sent a post" : "Sent you a post";
                    break;

                default:
                    displayMessage = lastMessage;
                    break;
            }
        }

        int partnerId = data.getPartnerId() != null ? data.getPartnerId(): -1;
        int unreadCount;
        synchronized (conversationUnread) {
            unreadCount = conversationUnread.getOrDefault(partnerId, 0);
        }

        if (unreadCount > 0) {
            holder.txtUnreadCount.setVisibility(View.VISIBLE);

            if (unreadCount > 99) {
                holder.txtUnreadCount.setText("99+");
            } else {
                holder.txtUnreadCount.setText(String.valueOf(unreadCount));
            }

        } else {
            holder.txtUnreadCount.setVisibility(View.GONE);
        }


        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onLongClick(data, holder.getAdapterPosition());
            }
            return true;
        });

        holder.txtLastMessage.setText(displayMessage);
        holder.txtTime.setText(getTimeAgo(data.getLastMessageAt()));

        String url = data.getAvatarUrl();
        if (url != null && !url.isEmpty()) {
            if (!url.startsWith("http")) url = ApiConstants.IMAGE_BASE_URL + url;


            Glide.with(context)
                    .load(url)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .centerCrop()
                    .into(holder.imgProfile);
        } else {
            holder.imgProfile.setImageResource(R.drawable.logo);
        }

        holder.itemView.setOnClickListener(v -> {
            listener.onConversationClick(data);
        });


        if (data.getIsMuted() != null && data.getIsMuted() == 1) {
            holder.mute.setVisibility(View.VISIBLE);
        } else {
            holder.mute.setVisibility(View.GONE);
        }


        if (data.getIsPinned() != null && data.getIsPinned() == 1) {
            holder.pin.setVisibility(View.VISIBLE);
        } else {
            holder.pin.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProfile;
        TextView txtName, txtLastMessage, txtTime;

        MaterialCardView mute, pin;
        MaterialButton txtUnreadCount;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgProfile = itemView.findViewById(R.id.notiRes);
            txtName = itemView.findViewById(R.id.notiName);
            txtLastMessage = itemView.findViewById(R.id.notiTitle);
            txtTime = itemView.findViewById(R.id.notiDate );
            txtUnreadCount = itemView.findViewById(R.id.txtUnreadCount);
            mute = itemView.findViewById(R.id.mute);
            pin = itemView.findViewById(R.id.pinned);
        }
    }
}
