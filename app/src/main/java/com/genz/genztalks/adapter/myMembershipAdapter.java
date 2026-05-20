package com.genz.genztalks.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.model.data.myMembershipData;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class myMembershipAdapter extends RecyclerView.Adapter<myMembershipAdapter.ViewHolder> {

    private Context context;
    private List<myMembershipData> list;

    private OnRebuyClickListener listener;

    public interface OnRebuyClickListener {
        void onRebuyClick(int bundleId);
    }

    public myMembershipAdapter(Context context, List<myMembershipData> list, OnRebuyClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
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

        myMembershipData item = list.get(position);

        holder.txtAmount.setText("🪙 " + item.getPriceCoins());
        holder.txtType.setText(item.getTitle());
        holder.txtDescription.setText("Duration: " + item.getDurationDays() + " days");

        if (item.getIsActive() == 1) {
            holder.txtReference.setVisibility(View.VISIBLE);
            holder.txtReference.setText("Active");
        } else {
            holder.txtReference.setVisibility(View.VISIBLE);
            holder.txtReference.setText("Paused");
        }

        holder.btnBuyNow.setText("Re-buy");

        holder.btnBuyNow.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRebuyClick(item.getBundleId());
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

