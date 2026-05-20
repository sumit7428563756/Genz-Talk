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
import com.genz.genztalks.model.data.blockedData;
import com.genz.genztalks.network.ApiConstants;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class BlockedAdapter extends RecyclerView.Adapter<BlockedAdapter.BlockedViewHolder> {

    Context context;
    List<blockedData> list;
    OnUnblockClickListener listener;

    public interface OnUnblockClickListener {
        void onUnblock(blockedData data, int position);
    }

    public BlockedAdapter(Context context, List<blockedData> list, OnUnblockClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BlockedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.blocked_layout, parent, false);
        return new BlockedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BlockedViewHolder holder, int position) {

        blockedData data = list.get(position);

        holder.blockName.setText(data.getFullName());
        holder.blockTitle.setText(data.getUserName());
        holder.blockDate.setText(getTimeAgo(data.getBlockedAt()));



        String url = data.getAvatarUrl();
        if (url != null && !url.isEmpty()) {
            if (!url.startsWith("http")) url = ApiConstants.IMAGE_BASE_URL + url;


            Glide.with(context)
                    .load(url)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .centerCrop()
                    .into(holder.blockRes);
        } else {
            holder.blockRes.setImageResource(R.drawable.logo);
        }

        holder.unblockbtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onUnblock(data, position);
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateList(List<blockedData> newList) {
        list.clear();
        list.addAll(newList);
        notifyDataSetChanged();
    }

    public static class BlockedViewHolder extends RecyclerView.ViewHolder {

        ImageView blockRes;
        TextView blockName, blockTitle, blockDate;
        MaterialButton unblockbtn;

        public BlockedViewHolder(@NonNull View itemView) {
            super(itemView);

            blockRes = itemView.findViewById(R.id.blockRes);
            blockName = itemView.findViewById(R.id.blockName);
            blockTitle = itemView.findViewById(R.id.blockTitle);
            blockDate = itemView.findViewById(R.id.blockDate);
            unblockbtn = itemView.findViewById(R.id.unblockbtn);
        }
    }
}
