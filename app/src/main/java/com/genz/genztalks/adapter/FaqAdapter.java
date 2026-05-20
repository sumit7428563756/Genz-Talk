package com.genz.genztalks.adapter;

import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;

import java.util.List;
import java.util.Locale;

public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.ViewHolder> {

    public static class FaqItem {
        public final String question;
        public final String answer;
        public boolean expanded;

        public FaqItem(String question, String answer) {
            this.question = question == null ? "" : question.trim();
            this.answer = answer == null ? "" : answer.trim();
        }
    }

    private final List<FaqItem> items;
    private RecyclerView attachedRecycler;

    public FaqAdapter(List<FaqItem> items) {
        this.items = items;
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        this.attachedRecycler = recyclerView;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_faq, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FaqItem item = items.get(position);

        holder.index.setText(String.format(Locale.getDefault(), "%d", position + 1));

        holder.question.setText(renderHtml(item.question));

        if (!item.answer.isEmpty()) {
            holder.answer.setText(renderHtml(item.answer));
            holder.answer.setMovementMethod(LinkMovementMethod.getInstance());
        } else {
            holder.answer.setText("");
        }

        applyExpandedState(holder, item.expanded, false);

        holder.header.setOnClickListener(v -> {
            boolean willExpand = !item.expanded;

            // Optional: collapse any previously open item (single-open accordion)
            if (willExpand) {
                collapseOthers(holder.getBindingAdapterPosition());
            }

            item.expanded = willExpand;

            if (attachedRecycler != null) {
                AutoTransition transition = new AutoTransition();
                transition.setDuration(220);
                TransitionManager.beginDelayedTransition(attachedRecycler, transition);
            }

            applyExpandedState(holder, item.expanded, true);
        });
    }

    private void collapseOthers(int keepPosition) {
        for (int i = 0; i < items.size(); i++) {
            if (i == keepPosition) continue;
            if (items.get(i).expanded) {
                items.get(i).expanded = false;
                notifyItemChanged(i);
            }
        }
    }

    private void applyExpandedState(ViewHolder holder, boolean expanded, boolean animate) {
        holder.answerContainer.setVisibility(expanded ? View.VISIBLE : View.GONE);
        float rotation = expanded ? 180f : 0f;
        if (animate) {
            holder.chevron.animate()
                    .rotation(rotation)
                    .setDuration(220)
                    .start();
        } else {
            holder.chevron.setRotation(rotation);
        }
    }

    private CharSequence renderHtml(String raw) {
        if (raw == null) return "";
        if (raw.contains("<") && raw.contains(">")) {
            return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY);
        }
        return raw;
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        LinearLayout header;
        LinearLayout answerContainer;
        TextView index;
        TextView question;
        TextView answer;
        ImageView chevron;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            header = itemView.findViewById(R.id.faqHeader);
            answerContainer = itemView.findViewById(R.id.faqAnswerContainer);
            index = itemView.findViewById(R.id.faqIndex);
            question = itemView.findViewById(R.id.faqQuestion);
            answer = itemView.findViewById(R.id.faqAnswer);
            chevron = itemView.findViewById(R.id.faqChevron);
        }
    }
}
