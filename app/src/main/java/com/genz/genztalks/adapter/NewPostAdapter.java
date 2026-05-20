package com.genz.genztalks.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.utils.MediaItem;

import java.util.ArrayList;

public class NewPostAdapter extends RecyclerView.Adapter<NewPostAdapter.MediaViewHolder> {

    public interface OnMediaActionListener {
        void onMediaListChanged();
    }

    private ArrayList<MediaItem> mediaList;
    private Context context;
    private final OnMediaActionListener listener;

    public NewPostAdapter(Context context, ArrayList<MediaItem> mediaList, OnMediaActionListener listener) {
        this.context = context;
        this.mediaList = mediaList;
        this.listener = listener;
    }

    public static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView imgMedia, imgVideoIcon,imgDelete;

        public MediaViewHolder(@NonNull View itemView) {
            super(itemView);
            imgMedia = itemView.findViewById(R.id.imgMedia);
            imgVideoIcon = itemView.findViewById(R.id.imgVideoIcon);
            imgDelete = itemView.findViewById(R.id.imgDelete);
        }
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_new_post, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        MediaItem item = mediaList.get(position);

        if (item.getType().startsWith("image")) {
            holder.imgMedia.setVisibility(View.VISIBLE);
            holder.imgVideoIcon.setVisibility(View.GONE);

            Glide.with(context)
                    .load(Uri.parse(item.getUri()))
                    .placeholder(R.drawable.bg_media_rounded)
                    .centerCrop()
                    .into(holder.imgMedia);

        } else {
            holder.imgMedia.setVisibility(View.VISIBLE);
            holder.imgVideoIcon.setVisibility(View.VISIBLE);

            Glide.with(context)
                    .load(Uri.parse(item.getUri()))
                    .placeholder(R.drawable.bg_media_rounded)
                    .centerCrop()
                    .into(holder.imgMedia);
        }

        // Delete item
        holder.imgDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                mediaList.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, mediaList.size());
                if (listener != null) {
                    listener.onMediaListChanged();
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        return mediaList.size();
    }
}
