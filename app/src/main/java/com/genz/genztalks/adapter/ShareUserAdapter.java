package com.genz.genztalks.adapter;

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
import com.genz.genztalks.model.data.UserData;

import java.util.List;
public class ShareUserAdapter extends RecyclerView.Adapter<ShareUserAdapter.ViewHolder> {

    Context context;
    List<Integer> ids;
    List<String> names;
    List<String> profiles;
    OnUserClick listener;

    public interface OnUserClick{
        void onClick(int userId);
    }

    public ShareUserAdapter(Context context,
                            List<Integer> ids,
                            List<String> names,
                            List<String> profiles,
                            OnUserClick listener){

        this.context = context;
        this.ids = ids;
        this.names = names;
        this.profiles = profiles;
        this.listener = listener;
        setHasStableIds(true);
    }

    public void updateList(List<Integer> newIds,
                           List<String> newNames,
                           List<String> newProfiles){
        int oldSize = ids.size();
        ids.clear();
        names.clear();
        profiles.clear();
        ids.addAll(newIds);
        names.addAll(newNames);
        profiles.addAll(newProfiles);
        if (oldSize == 0) {
            notifyItemRangeInserted(0, ids.size());
        } else if (ids.size() == oldSize) {
            notifyItemRangeChanged(0, ids.size());
        } else {
            notifyDataSetChanged();
        }
    }

    @Override
    public long getItemId(int position) {
        return ids.get(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_share_user,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        holder.name.setText(names.get(position));

        String imageUrl = profiles.get(position);

        Glide.with(context)
                .load(imageUrl != null && !imageUrl.isEmpty() ? imageUrl : R.drawable.logo)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(holder.image);

//        holder.itemView.setOnClickListener(v ->
//                listener.onClick(ids.get(position))
//        );

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onClick(ids.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return ids.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder{

        ImageView image;
        TextView name;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            image = itemView.findViewById(R.id.userImage);
            name = itemView.findViewById(R.id.userName);
        }
    }
}