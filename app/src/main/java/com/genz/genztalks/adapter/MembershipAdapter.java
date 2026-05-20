package com.genz.genztalks.adapter;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.model.data.MembershipData;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MembershipAdapter extends RecyclerView.Adapter<MembershipAdapter.ViewHolder> {

    private Context context;
    private List<MembershipData> list;
    private OnBuyClickListener listener;

    private int activeBundleId = -1;


    public void setActiveBundleId(int activeBundleId) {
        this.activeBundleId = activeBundleId;
        notifyDataSetChanged();
    }

    public MembershipAdapter(Context context, List<MembershipData> list,
                             int activeBundleId,
                             OnBuyClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        this.activeBundleId = activeBundleId;
    }

    public interface OnBuyClickListener {
        void onBuyClick(MembershipData data);
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_membership, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        MembershipData item = list.get(position);


        holder.txtAmount.setText("🪙 " + item.getPriceCoins());
        holder.txtType.setText(item.getName());
        holder.txtDescription.setText("Duration: " + item.getDurationDays() + " days");

//        boolean active = item.getIsActive() == 1;
//        holder.txtReference.setText(active ? "Active" : "Inactive");
//        holder.txtReference.setTextColor(ContextCompat.getColor(context,
//                active ? R.color.green_500 : R.color.auth_text_secondary));
//        holder.txtDate.setText(getTimeAgo(item.getCreatedAt()));


        if (item.getId() == activeBundleId) {
            holder.txtReference.setVisibility(View.VISIBLE);
            holder.txtReference.setText("Active");
        } else {
            holder.txtReference.setVisibility(View.GONE);
        }


        holder.btnBuyNow.setOnClickListener(v -> {

            if (listener != null) {
                listener.onBuyClick(item);
            }

        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAmount, txtType, txtDescription, txtReference;
        MaterialButton btnBuyNow;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtType = itemView.findViewById(R.id.txtType);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtReference = itemView.findViewById(R.id.txtReference);
            btnBuyNow = itemView.findViewById(R.id.btnBuyNow);
        }
    }
}