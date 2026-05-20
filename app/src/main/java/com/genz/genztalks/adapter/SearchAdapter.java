package com.genz.genztalks.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.model.data.searchData;
import com.genz.genztalks.network.ApiConstants;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    Context context;
    List<searchData> list = new ArrayList<>();

    public SearchAdapter(Context context) {
        this.context = context;
    }

    public void setData(List<searchData> newList) {
        list.clear();
        if (newList != null) {
            list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        searchData user = list.get(position);

        holder.fullName.setText(user.getFullName());
        holder.userName.setText("@" + user.getUserName());


        Glide.with(context)
                .load(ApiConstants.IMAGE_BASE_URL + user.getAvatarUrl())
                .placeholder(R.drawable.logo)
                .into(holder.userPic);

        holder.searchlyt.setOnClickListener(v -> {

            int user_Id = user.getId();

            Intent intent = new Intent(context, UserProfileActivity.class);
            intent.putExtra("USER_ID", user_Id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView userPic;
        TextView fullName, userName;
        MaterialCardView searchlyt;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            userPic = itemView.findViewById(R.id.notiRes);
            fullName = itemView.findViewById(R.id.notiName);
            userName = itemView.findViewById(R.id.username);
            searchlyt = itemView.findViewById(R.id.searchCard);
        }
    }
}
