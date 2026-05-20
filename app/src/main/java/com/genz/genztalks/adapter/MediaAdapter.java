package com.genz.genztalks.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.utils.MediaItem;

import java.util.List;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.ViewHolder> {

    private final Context context;
    private final List<MediaItem> list;

    public MediaAdapter(Context context, List<MediaItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_media_preview, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MediaItem item = list.get(position);
        Uri uri = Uri.parse(item.getUri());

        // Load image or video thumbnail using Glide
        if (item.getType() != null) {
            if (item.getType().startsWith("image")) {
                Glide.with(context)
                        .load(uri)
                        .centerCrop()
                        .placeholder(R.drawable.logo)
                        .into(holder.imgMedia);
                holder.imgVideoIcon.setVisibility(View.GONE);
            } else if (item.getType().startsWith("video")) {
                Glide.with(context)
                        .load(uri)
                        .centerCrop()
                        .placeholder(R.drawable.play_button)
                        .into(holder.imgMedia);
                holder.imgVideoIcon.setVisibility(View.VISIBLE);
            } else {
                // fallback
                holder.imgMedia.setImageResource(R.drawable.logo);
                holder.imgVideoIcon.setVisibility(View.GONE);
            }
        } else {
            holder.imgMedia.setImageResource(R.drawable.logo);
            holder.imgVideoIcon.setVisibility(View.GONE);
        }

        holder.imgDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                list.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, list.size());
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMedia, imgVideoIcon,imgDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMedia = itemView.findViewById(R.id.imgMedia);
            imgVideoIcon = itemView.findViewById(R.id.imgVideoIcon);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }
}
