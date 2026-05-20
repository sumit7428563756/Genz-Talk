package com.genz.genztalks.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.model.data.bundlesData;


import java.util.List;

public class BundleAdapter extends RecyclerView.Adapter<BundleAdapter.BundleViewHolder> {

    Context context;
    List<bundlesData> list;
    OnBundleClick listener;

    public interface OnBundleClick{
        void onClick(bundlesData bundle);
    }

    public BundleAdapter(Context context, List<bundlesData> list, OnBundleClick listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BundleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context).inflate(R.layout.item_bundles,parent,false);
        return new BundleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BundleViewHolder holder, int position) {

        bundlesData bundle = list.get(position);

        holder.price.setText("₹ " + bundle.getPrice());
        holder.coins.setText(bundle.getCoins() + " Coins");

        holder.itemView.setOnClickListener(v -> {
            if(listener != null){
                listener.onClick(bundle);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class BundleViewHolder extends RecyclerView.ViewHolder{

        TextView price,coins;

        public BundleViewHolder(@NonNull View itemView) {
            super(itemView);

            price = itemView.findViewById(R.id.txtPrice);
            coins = itemView.findViewById(R.id.txtCoins);
        }
    }

}