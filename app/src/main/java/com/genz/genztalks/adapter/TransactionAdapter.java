package com.genz.genztalks.adapter;

import android.content.Context;
import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.model.data.transactionData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public static final String FILTER_ALL = "all";
    public static final String FILTER_CREDIT = "credit";
    public static final String FILTER_DEBIT = "debit";

    private final Context context;
    private final List<transactionData> sourceList = new ArrayList<>();
    private final List<transactionData> filteredList = new ArrayList<>();
    private String currentFilter = FILTER_ALL;

    public TransactionAdapter(Context context) {
        this.context = context;
        setHasStableIds(true);
    }

    public void setList(List<transactionData> list){
        sourceList.clear();
        if (list != null) {
            sourceList.addAll(list);
        }
        applyFilter(currentFilter);
    }

    public void applyFilter(String filter) {
        currentFilter = filter == null ? FILTER_ALL : filter;
        filteredList.clear();
        for (transactionData item : sourceList) {
            boolean isCredit = isCredit(item);
            if (FILTER_CREDIT.equals(currentFilter) && !isCredit) {
                continue;
            }
            if (FILTER_DEBIT.equals(currentFilter) && isCredit) {
                continue;
            }
            filteredList.add(item);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_transactions,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        transactionData item = filteredList.get(position);
        boolean credit = isCredit(item);
        String amountPrefix = credit ? "+ " : "- ";

        holder.txtDescription.setText(getSafeDescription(item));
        holder.txtAmount.setText(amountPrefix + "🪙 " + getSafeAmount(item));
        holder.txtAmount.setTextColor(Color.parseColor(credit ? "#1D9B5B" : "#E04D4D"));
        holder.txtType.setText(credit ? "CREDIT" : "DEBIT");
        holder.txtReference.setText("Ref: " + safeText(item.getReferenceId()));
        holder.txtDate.setText(getTimeAgo(item.getCreatedAt()));

        String status = item.getStatus();

        if (status != null && !status.trim().isEmpty()) {

            holder.status.setVisibility(View.VISIBLE);

            String prefix = "Status : ";
            String fullText = prefix + status;

            SpannableString spannable = new SpannableString(fullText);


            spannable.setSpan(
                    new ForegroundColorSpan(Color.BLACK),
                    0,
                    prefix.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );


            int statusColor;
            if (status.equalsIgnoreCase("pending")) {
                statusColor = Color.parseColor("#FFC107");
            } else if (status.equalsIgnoreCase("rejected")) {
                statusColor = Color.RED;
            } else if (status.equalsIgnoreCase("completed")) {
                statusColor = Color.parseColor("#1D9B5B");
            } else {
                statusColor = Color.BLACK;
            }


            spannable.setSpan(
                    new ForegroundColorSpan(statusColor),
                    prefix.length(),
                    fullText.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            holder.status.setText(spannable);

        } else {
            holder.status.setVisibility(View.GONE);
        }
    }

    @Override
    public long getItemId(int position) {
        transactionData item = filteredList.get(position);
        if (item.getId() != null) {
            return item.getId();
        }
        return (item.getCreatedAt() + "_" + item.getAmount()).hashCode();
    }

    private boolean isCredit(transactionData item) {
        String type = item.getType() == null ? "" : item.getType().toLowerCase();
        return type.contains("earnings") || type.contains("recharge") || type.contains("credit");
    }

    private String getSafeAmount(transactionData item) {
        String amount = item.getAmount();
        return amount == null || amount.trim().isEmpty() ? "0" : amount;
    }

    private String getSafeDescription(transactionData item) {
        String description = item.getDescription();
        if (description != null && !description.trim().isEmpty()) {
            return description;
        }
        return safeText(item.getType());
    }

    private String safeText(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }


    public static String getTimeAgo(String createdAt) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date pastDate = sdf.parse(createdAt);
            Date now = new Date();

            long seconds = (now.getTime() - pastDate.getTime()) / 1000;

            if (seconds < 60) {
                return "Just now";
            }

            long minutes = seconds / 60;
            if (minutes < 60) {
                return minutes + " minutes ago";
            }

            long hours = minutes / 60;
            if (hours < 24) {
                return hours + " hours ago";
            }

            long days = hours / 24;
            if (days < 7) {
                return days + " days ago";
            }

            long weeks = days / 7;
            if (weeks < 4) {
                return weeks + " weeks ago";
            }

            long months = days / 30;
            if (months < 12) {
                return months + " months ago";
            }

            long years = days / 365;
            return years + " years ago";

        } catch (Exception e) {
            e.printStackTrace();
            return createdAt;
        }
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtAmount, txtType, txtDescription, txtReference, txtDate,status;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtType = itemView.findViewById(R.id.txtType);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtReference = itemView.findViewById(R.id.txtReference);
            txtDate = itemView.findViewById(R.id.txtDate);
            status = itemView.findViewById(R.id.status);
        }
    }
}