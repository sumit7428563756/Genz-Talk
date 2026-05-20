package com.genz.genztalks.adapter;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.model.data.suggestData;
import com.genz.genztalks.network.ApiConstants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class SuggestionAdapter extends RecyclerView.Adapter<SuggestionAdapter.SuggestionVH> {

    private final List<suggestData> suggestionList;
    private OnSuggestionFollowClickListener listener;

    public interface OnSuggestionFollowClickListener {
        void onFollowClick(suggestData model, int position);
    }

    public void setOnFollowClickListener(OnSuggestionFollowClickListener listener) {
        this.listener = listener;
    }

    public SuggestionAdapter(List<suggestData> suggestionList) {
        this.suggestionList = suggestionList;
    }

    @NonNull
    @Override
    public SuggestionVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_suggestion_layout, parent, false);
        return new SuggestionVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SuggestionVH holder, int position) {
        holder.bind(suggestionList.get(position), listener, position);
    }

    @Override
    public int getItemCount() {
        return suggestionList == null ? 0 : suggestionList.size();
    }

    static class SuggestionVH extends RecyclerView.ViewHolder {

       private ImageView profileImage;
       private TextView  fullname;

        private MaterialButton followBtn;

        public SuggestionVH(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.suggestImg);
           fullname = itemView.findViewById(R.id.suggestName);
            followBtn = itemView.findViewById(R.id.followCard);
//            followtxt = itemView.findViewById(R.id.followText);
        }

        void bind(suggestData data,OnSuggestionFollowClickListener listener, int position) {
            if (data == null) return;

            Context context = itemView.getContext();

            fullname.setText(data.getFullName());

            String avatar = data.getAvatarUrl();
            if (avatar != null && !avatar.startsWith("http")) {
                avatar = ApiConstants.IMAGE_BASE_URL + avatar;
            }

            Glide.with(context)
                    .load(avatar)
                    .placeholder(R.drawable.logo)
                    .error(R.drawable.logo)
                    .circleCrop()
                    .into(profileImage);

            if (data.isFollowing()) {
                followBtn.setText("Following");
                followBtn.setEnabled(false);
                followBtn.setAlpha(0.6f);
            } else {
                followBtn.setText("Follow");
                followBtn.setEnabled(true);
                followBtn.setAlpha(1f);
            }

            followBtn.setOnClickListener(v -> {
                followBtn.setText("Following");
            });


            followBtn.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFollowClick(data, position);
                }
            });

            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, UserProfileActivity.class);
                intent.putExtra("USER_ID", data.getId());
                context.startActivity(intent);
            });
        }
    }
}
