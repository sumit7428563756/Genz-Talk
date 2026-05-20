package com.genz.genztalks.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;


import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.model.data.followerData;
import com.genz.genztalks.model.data.followingData;
import com.genz.genztalks.network.ApiConstants;

import java.util.ArrayList;
import java.util.List;

public class FollowingAdapter extends RecyclerView.Adapter<FollowingAdapter.FollowingVH> {

    private final Context context;
    private final List<followingData> originalList = new ArrayList<>();
    private final List<followingData> filteredList = new ArrayList<>();

    public FollowingAdapter(Context context) {
        this.context = context;
    }

    public void setFollowing(List<followingData> newList) {
        originalList.clear();
        filteredList.clear();

        if (newList != null) {
            originalList.addAll(newList);
            filteredList.addAll(newList);
        }

        notifyDataSetChanged();
    }

    public void filter(String text) {

        filteredList.clear();

        if (text == null || text.trim().isEmpty()) {
            filteredList.addAll(originalList);
        } else {

            String query = text.toLowerCase().trim();

            for (followingData model : originalList) {
                if (model.getFullName() != null &&
                        model.getFullName().toLowerCase().contains(query)) {

                    filteredList.add(model);
                }
            }
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FollowingVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_followers, parent, false);
        return new FollowingVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FollowingVH holder, int position) {

        followingData model = filteredList.get(position);
        if (model == null) return;

        holder.name.setText(model.getFullName());


        holder.username.setText("ID: " + model.getId());

        holder.followerlyt.setOnClickListener(v -> {

            Intent intent = new Intent(context, UserProfileActivity.class);
            intent.putExtra("USER_ID", model.getId());
            context.startActivity(intent);

        });

        String imageUrl = model.getAvatarUrl();

        if (imageUrl != null && !imageUrl.startsWith("http")) {
            imageUrl = ApiConstants.IMAGE_BASE_URL + imageUrl;
        }

        Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.logo)
                .circleCrop()
                .into(holder.profileImage);
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    static class FollowingVH extends RecyclerView.ViewHolder {

        ImageView profileImage;
        TextView name, username;
        ConstraintLayout followerlyt;

        public FollowingVH(@NonNull View itemView) {
            super(itemView);

            profileImage = itemView.findViewById(R.id.notiRes);
            name = itemView.findViewById(R.id.notiName);
            username = itemView.findViewById(R.id.username);
            followerlyt = itemView.findViewById(R.id.followerLyt);
        }
    }
}
