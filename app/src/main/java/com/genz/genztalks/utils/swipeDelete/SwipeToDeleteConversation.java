package com.genz.genztalks.utils.swipeDelete;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.adapter.ConversationAdapter;


public class SwipeToDeleteConversation extends ItemTouchHelper.SimpleCallback {

    private final ConversationAdapter adapter;
    private final Drawable deleteIcon;
    private final ColorDrawable background;

    private final int swipeWidth;
    private final int iconSize;

    public SwipeToDeleteConversation(ConversationAdapter adapter, Context context) {
        super(0, ItemTouchHelper.LEFT);

        this.adapter = adapter;
        background = new ColorDrawable(Color.RED);

        float density = context.getResources().getDisplayMetrics().density;
        swipeWidth = (int) (100 * density + 0.5f);
        iconSize = (int) (20 * density + 0.5f);

        deleteIcon = ContextCompat.getDrawable(context, R.drawable.delete);
        if (deleteIcon != null) deleteIcon.setTint(Color.WHITE);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView,
                          @NonNull RecyclerView.ViewHolder viewHolder,
                          @NonNull RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        int position = viewHolder.getAdapterPosition();

        if (position != RecyclerView.NO_POSITION) {
            adapter.deleteConversation(position);

            // IMPORTANT: UI refresh fix
            adapter.notifyItemChanged(position);
        }
    }

    @Override
    public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            float dX, float dY, int actionState,
                            boolean isCurrentlyActive) {

        View itemView = viewHolder.itemView;

        if (dX < 0) {
            float newDX = Math.max(dX, -swipeWidth); // LIMIT swipe

            super.onChildDraw(c, recyclerView, viewHolder, newDX, dY, actionState, isCurrentlyActive);

            // FIXED background (no white gap)
            background.setBounds(
                    itemView.getRight() - swipeWidth,
                    itemView.getTop(),
                    itemView.getRight(),
                    itemView.getBottom()
            );
            background.draw(c);

            // center icon
            int iconLeft = itemView.getRight() - swipeWidth / 2 - iconSize / 2;
            int iconTop = itemView.getTop() + (itemView.getHeight() - iconSize) / 2;
            int iconRight = iconLeft + iconSize;
            int iconBottom = iconTop + iconSize;

            if (deleteIcon != null) {
                deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                deleteIcon.draw(c);
            }

        } else {
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    }
}