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
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class PostPreviewThumbAdapter extends RecyclerView.Adapter<PostPreviewThumbAdapter.ThumbViewHolder> {

    public interface OnThumbClickListener {
        void onThumbClick(int position);
    }

    private final Context context;
    private final ArrayList<MediaItem> mediaList;
    private final OnThumbClickListener listener;
    private int selectedPosition = 0;

    public PostPreviewThumbAdapter(Context context, ArrayList<MediaItem> mediaList, OnThumbClickListener listener) {
        this.context = context;
        this.mediaList = mediaList;
        this.listener = listener;
    }

    public void setSelectedPosition(int position) {
        int old = selectedPosition;
        selectedPosition = position;
        if (old >= 0) notifyItemChanged(old);
        if (selectedPosition >= 0) notifyItemChanged(selectedPosition);
    }

    @NonNull
    @Override
    public ThumbViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_new_post_thumb, parent, false);
        return new ThumbViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThumbViewHolder holder, int position) {
        MediaItem item = mediaList.get(position);
        Glide.with(context)
                .load(Uri.parse(item.getUri()))
                .centerCrop()
                .placeholder(R.drawable.bg_media_rounded)
                .into(holder.thumbImage);

        holder.thumbVideoIcon.setVisibility(item.getType().startsWith("video") ? View.VISIBLE : View.GONE);
        holder.card.setStrokeWidth(position == selectedPosition ? 2 : 1);
        holder.card.setStrokeColor(context.getResources().getColor(position == selectedPosition ? R.color.wallet_brand : R.color.wallet_surface_stroke));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onThumbClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mediaList.size();
    }

    static class ThumbViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        ImageView thumbImage, thumbVideoIcon;

        ThumbViewHolder(@NonNull View itemView) {
            super(itemView);
            card = (MaterialCardView) itemView;
            thumbImage = itemView.findViewById(R.id.thumbImage);
            thumbVideoIcon = itemView.findViewById(R.id.thumbVideoIcon);
        }
    }
}
