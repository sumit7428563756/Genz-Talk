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
import com.genz.genztalks.model.data.viewersData;
import com.genz.genztalks.network.ApiConstants;

import java.util.ArrayList;
import java.util.List;

public class ViewersAdapter extends RecyclerView.Adapter<ViewersAdapter.ViewHolder> {

    Context context;
    List<viewersData> list = new ArrayList<>();

    public ViewersAdapter(Context context, List<viewersData> list) {
        this.context = context;
        this.list = list;
    }

    public void updateList(List<viewersData> newList) {
        list.clear();
        list.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_viewerslist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        viewersData model = list.get(position);

        holder.txtName.setText(model.getFullName());
        holder.txtTime.setText(getTimeAgo(model.getCreatedAt()));


        String avatar = model.getAvatarUrl();
        if (avatar != null && !avatar.startsWith("http")) {
            avatar = ApiConstants.IMAGE_BASE_URL + avatar;
        }

        Glide.with(context)
                .load(avatar)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .circleCrop()
                .into(holder.pic);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView pic;
        TextView txtName, txtTime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            pic = itemView.findViewById(R.id.storyImg);
            txtName = itemView.findViewById(R.id.txtName);
            txtTime = itemView.findViewById(R.id.txtTime);
        }
    }
}
