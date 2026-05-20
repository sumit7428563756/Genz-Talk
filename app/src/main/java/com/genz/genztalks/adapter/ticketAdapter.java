package com.genz.genztalks.adapter;

import static com.genz.genztalks.activities.story.MyStoryActivity.getTimeAgo;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.model.data.ticketData;

import java.util.List;
import java.util.Locale;

public class ticketAdapter extends RecyclerView.Adapter<ticketAdapter.ViewHolder> {

    List<ticketData> list;

    public ticketAdapter(List<ticketData> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        ticketData data = list.get(position);

        holder.txtSubject.setText(data.getSubject());
        holder.txtType.setText(data.getCategory());
        holder.txtDescription.setText(data.getDescription());
        holder.txtDate.setText(getTimeAgo(data.getCreatedAt()));

        String status = data.getStatus() == null ? "" : data.getStatus().trim();
        holder.txtStatus.setText(status.isEmpty()
                ? "unknown"
                : status.toLowerCase(Locale.ROOT));

        applyStatusChipStyle(holder.txtStatus, status);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    private void applyStatusChipStyle(TextView chip, String status) {

        int baseColor;

        String s = status == null ? "" : status.toLowerCase(Locale.ROOT);

        switch (s) {
            case "closed":
            case "resolved":
            case "solved":
                baseColor = ContextCompat.getColor(chip.getContext(), R.color.green_500);
                break;
            case "pending":
            case "in_progress":
            case "processing":
                baseColor = Color.parseColor("#F59E0B");
                break;
            case "rejected":
            case "cancelled":
            case "canceled":
                baseColor = ContextCompat.getColor(chip.getContext(), R.color.red_color);
                break;
            case "open":
            default:
                baseColor = ContextCompat.getColor(chip.getContext(), R.color.auth_accent);
                break;
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(chip, 100));
        bg.setColor((baseColor & 0x00FFFFFF) | 0x1A000000);
        bg.setStroke((int) dp(chip, 1), (baseColor & 0x00FFFFFF) | 0x33000000);

        chip.setBackground(bg);
        chip.setTextColor(baseColor);
    }

    private float dp(View v, float value) {
        return value * v.getResources().getDisplayMetrics().density;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtSubject, txtType, txtDescription, txtStatus, txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtSubject = itemView.findViewById(R.id.txtSubject);
            txtType = itemView.findViewById(R.id.txtType);
            txtDescription = itemView.findViewById(R.id.txtDescription);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            txtDate = itemView.findViewById(R.id.txtDate);
        }
    }
}
