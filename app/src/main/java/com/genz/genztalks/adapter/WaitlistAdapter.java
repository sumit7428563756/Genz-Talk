package com.genz.genztalks.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.model.response.getWaitlistResponse;
import com.genz.genztalks.network.ApiConstants;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class WaitlistAdapter extends RecyclerView.Adapter<WaitlistAdapter.ViewHolder> {

    private List<getWaitlistResponse.WaitlistItem> list;

    private OnCardClickListner onCardClickListner;

    public interface OnCardClickListner {
        void onCardClick(int userId);
    }


    public void removeItemByUserId(int userId) {

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getUserId() == userId) {

                list.remove(i);
                notifyItemRemoved(i);
                notifyItemRangeChanged(i, list.size());

                break;
            }
        }
    }


    public void setOnCardClickListner(OnCardClickListner onCardClickListner) {
        this.onCardClickListner = onCardClickListner;
    }

    public WaitlistAdapter(List<getWaitlistResponse.WaitlistItem> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_waitlist, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        getWaitlistResponse.WaitlistItem item = list.get(position);

        holder.name.setText(item.getFullName());
        holder.username.setText(item.getUsername());
        holder.joined.setText(item.getJoinedAt());

        String url = ApiConstants.IMAGE_BASE_URL + item.getAvatarUrl();

        Glide.with(holder.itemView.getContext())
                .load(url)
                .placeholder(R.drawable.man)
                .into(holder.avatar);

        holder.card.setOnClickListener(view -> {

            if(onCardClickListner != null){
                onCardClickListner.onCardClick(item.getUserId());
            }

        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView name, username, joined;
        ImageView avatar;
         MaterialButton card;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.txtName);
            username = itemView.findViewById(R.id.txtUsername);
            joined = itemView.findViewById(R.id.txtJoined);
            avatar = itemView.findViewById(R.id.imgAvatar);
            card = itemView.findViewById(R.id.Card);
        }
    }
}