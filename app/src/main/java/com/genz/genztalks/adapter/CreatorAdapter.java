package com.genz.genztalks.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.call.AudioCallActivity;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.model.data.creatorData;
import com.genz.genztalks.model.data.favSearchData;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class CreatorAdapter extends RecyclerView.Adapter<CreatorAdapter.CreatorViewHolder> {

    //    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ITEM = 1;

    private Context context;
    private MainViewModel viewModel;

    private OnSearchListener searchListener;
    private int currentBalance = 0;

    private boolean isCallInProgress = false;

    private List<creatorData> list = new ArrayList<>();
    private List<favSearchData> searchList = new ArrayList<>();

    private boolean isSearching = false;

    public CreatorAdapter(Context context, MainViewModel viewModel, OnSearchListener listener, int currentBalance) {
        this.context = context;
        this.viewModel = viewModel;
        this.searchListener = listener;
        this.currentBalance = currentBalance;
        setHasStableIds(true);
    }

    public void setSearchData(List<favSearchData> data) {
        if (data == null) data = new ArrayList<>();
        searchList = new ArrayList<>(data);
        isSearching = true;
        notifyDataSetChanged();
    }

    public void setCurrentBalance(int balance) {
        this.currentBalance = balance;
        notifyDataSetChanged();
    }

    public void setData(List<creatorData> data) {
        if (data == null) data = new ArrayList<>();
        list = new ArrayList<>(data);
        isSearching = false;
        notifyDataSetChanged();
    }

    public interface OnSearchListener {
        void onSearch(String query);
    }


//    @Override
//    public int getItemCount() {
//        int dataSize = getDataSize();
//        return dataSize + 1;
//    }


    @Override
    public int getItemCount() {
        return getDataSize();
    }

    @Override
    public long getItemId(int position) {
        if (position == 0) return Long.MIN_VALUE;
        int index = getDataIndex(position);
        if (index < 0 || index >= getDataSize()) return RecyclerView.NO_ID;
        if (isSearching) return searchList.get(index).getId();
        return list.get(index).getId();
    }

//    @Override
//    public int getItemViewType(int position) {
//        if (position == 0) {
//            return TYPE_HEADER;
//        }
//        return TYPE_ITEM;
//    }


    @NonNull
    @Override
    public CreatorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

//        if (viewType == TYPE_HEADER) {
//            View view = LayoutInflater.from(context)
//                    .inflate(R.layout.header_gt, parent, false);
//            return new HeaderViewHolder(view);
//        } else {
//            View view = LayoutInflater.from(context)
//                    .inflate(R.layout.grid_card, parent, false);
//            return new CreatorViewHolder(view);
//        }

        View view = LayoutInflater.from(context)
                .inflate(R.layout.grid_card, parent, false);

        return new CreatorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CreatorViewHolder vh, int position) {

//        if (holder instanceof HeaderViewHolder) return;
//        CreatorViewHolder vh = (CreatorViewHolder) holder;
        int dataIndex = getDataIndex(position);

        if (isSearching) {

            favSearchData item = searchList.get(dataIndex);

            vh.name.setText(item.getFullName());
            vh.username.setText(item.getUserName());
            vh.rate.setText("🪙 " + item.getCallRate() + " /min");

            String AvailabilityStatus = item.getAvailabilityStatus();


            vh.call.setText("Call");
            vh.status.setVisibility(View.VISIBLE);

            Boolean isOnWaitlist = item.getOnWaitlist();

            if ("online".equalsIgnoreCase(AvailabilityStatus)) {
                vh.status.setImageResource(R.drawable.green_dot);
                vh.online.setText("Online");
                vh.call.setText("Call");
            } else {
                vh.status.setImageResource(R.drawable.red_dot);
                vh.online.setText("Offline");

                if (isOnWaitlist != null && isOnWaitlist) {
                    vh.call.setText("Already in Waitlist");
                } else {
                    vh.call.setText("Join Waitlist");
                }
            }


            vh.call.setOnClickListener(v -> {

                int positionAdapter = vh.getAdapterPosition();

                if (isCallInProgress) return;

                if (currentBalance <= 0) {
                    Toast.makeText(context, "Low balance, recharge now", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (item.getIsBlocked() != null && item.getIsBlocked() == 1) {
                    Toast.makeText(context, "You blocked this account", Toast.LENGTH_SHORT).show();
                    return;
                }

//                int targetId;
//                String status;
//
//                if (isSearching) {
//                    targetId = searchList.get(dataIndex).getId();
//                    status = searchList.get(dataIndex).getAvailabilityStatus();
//                } else {
//                    targetId = list.get(dataIndex).getId();
//                    status = list.get(dataIndex).getAvailabilityStatus();
//                }

                int targetId = item.getId();
                String status = item.getAvailabilityStatus();

                if ("online".equalsIgnoreCase(status)) {

                    Intent intent = new Intent(context, AudioCallActivity.class);
                    intent.putExtra("USER_ID", targetId);
                    intent.putExtra("IS_INCOMING", false);
                    context.startActivity(intent);

                } else {

                    if (isOnWaitlist != null && isOnWaitlist) {
                        Toast.makeText(context, "Already in waitlist", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    showOfflineDialog(targetId,positionAdapter);
                }
            });

//            if (item.getIsFav() == 1) {
//                vh.star.setVisibility(View.VISIBLE);
//            } else {
//                vh.star.setVisibility(View.GONE);
//            }

            String url = ApiConstants.IMAGE_BASE_URL + item.getAvatarUrl();

            Glide.with(context)
                    .load(url)
                    .circleCrop()
                    .thumbnail(0.25f)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .dontAnimate()
                    .placeholder(R.drawable.logo)
                    .into(vh.image);

            vh.box.setOnClickListener(v -> {

                Intent intent = new Intent(context, UserProfileActivity.class);
                intent.putExtra("USER_ID", item.getId());
                context.startActivity(intent);

            });

        } else {

            creatorData item = list.get(dataIndex);


            vh.call.setOnClickListener(v -> {

                int positionAdapter = vh.getAdapterPosition();

                if (isCallInProgress) return;

                if (currentBalance <= 0) {
                    Toast.makeText(context, "Low balance, recharge now", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (item.getIsBlocked() != null && item.getIsBlocked() == 1) {
                    Toast.makeText(context, "You blocked this account", Toast.LENGTH_SHORT).show();
                    return;
                }

//                int targetId;
//                String status;
//
//                if (isSearching) {
//                    targetId = searchList.get(dataIndex).getId();
//                    status = searchList.get(dataIndex).getAvailabilityStatus();
//                } else {
//                    targetId = list.get(dataIndex).getId();
//                    status = list.get(dataIndex).getAvailabilityStatus();
//                }

                int targetId = item.getId();
                String status = item.getAvailabilityStatus();
                Boolean isOnWaitlist = item.getOnWaitlist();

                if ("online".equalsIgnoreCase(status)) {

                    Intent intent = new Intent(context, AudioCallActivity.class);
                    intent.putExtra("USER_ID", targetId);
                    intent.putExtra("IS_INCOMING", false);
                    context.startActivity(intent);

                } else {

                    if (isOnWaitlist != null && isOnWaitlist) {
                        Toast.makeText(context, "Already in Waitlist", Toast.LENGTH_SHORT).show();
                        return;
                    }


                    showOfflineDialog(targetId,positionAdapter);
                }
            });


            vh.name.setText(item.getFullName());
            vh.username.setText(item.getUserName());
            vh.rate.setText("🪙 " + item.getCallRate() + " /min");
//
//            if (item.getIsFav() == 1) {
//                vh.star.setVisibility(View.VISIBLE);
//            } else {
//                vh.star.setVisibility(View.GONE);
//            }

            String url = ApiConstants.IMAGE_BASE_URL + item.getAvatarUrl();

            Glide.with(context)
                    .load(url)
                    .circleCrop()
                    .thumbnail(0.25f)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .dontAnimate()
                    .placeholder(R.drawable.logo)
                    .into(vh.image);

            vh.box.setOnClickListener(v -> {

                Intent intent = new Intent(context, UserProfileActivity.class);
                intent.putExtra("USER_ID", item.getId());
                context.startActivity(intent);

            });

            String status = item.getAvailabilityStatus();

            vh.call.setText("Call");
            vh.status.setVisibility(View.VISIBLE);
            Boolean isOnWaitlist = item.getOnWaitlist();


            if ("online".equalsIgnoreCase(status)) {
                vh.status.setImageResource(R.drawable.green_dot);
                vh.online.setText("Online");
                vh.call.setText("Call");
            } else {
                vh.status.setImageResource(R.drawable.red_dot);
                vh.online.setText("Offline");
                if (isOnWaitlist != null && isOnWaitlist) {
                    vh.call.setText("Already in Waitlist");
                } else {
                    vh.call.setText("Join Waitlist");
                }
            }

        }
    }


//    class HeaderViewHolder extends RecyclerView.ViewHolder {
//
//        EditText search;
//
//        public HeaderViewHolder(@NonNull View itemView) {
//            super(itemView);
//
//            search = itemView.findViewById(R.id.searchInput);
//
//            search.addTextChangedListener(new TextWatcher() {
//
//                @Override
//                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//                }
//
//                @Override
//                public void onTextChanged(CharSequence s, int start, int before, int count) {
//
//                    if (searchListener != null) {
//                        searchListener.onSearch(s.toString().trim());
//                    }
//                }
//
//                @Override
//                public void afterTextChanged(Editable s) {
//                }
//            });
//        }
//    }

    class CreatorViewHolder extends RecyclerView.ViewHolder {

        ImageView image, star, status;
        TextView name, username, rate,online;
        ConstraintLayout box;
        MaterialButton call;

        public CreatorViewHolder(@NonNull View itemView) {
            super(itemView);

            image = itemView.findViewById(R.id.suggestImg);
            name = itemView.findViewById(R.id.Name);
            username = itemView.findViewById(R.id.userName);
            star = itemView.findViewById(R.id.star);
            status = itemView.findViewById(R.id.status);
            box = itemView.findViewById(R.id.box);
            call = itemView.findViewById(R.id.Call);
            rate = itemView.findViewById(R.id.rate);
            online = itemView.findViewById(R.id.online);
        }
    }

    private int getDataSize() {
        return isSearching ? searchList.size() : list.size();
    }

//    private int getDataIndex(int adapterPosition) {
//        return adapterPosition - 1;
//    }

    private int getDataIndex(int adapterPosition) {
        return adapterPosition;
    }

    private void showOfflineDialog(int userId, int position) {

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_offline_waitlist, null);

        MaterialButton btnJoin = view.findViewById(R.id.btnJoin);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancel);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(false)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnJoin.setOnClickListener(v -> {

            viewModel.joinWaitlist(userId).observeForever(resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case LOADING:
                        Toast.makeText(context,
                                "Joining waitlist...",
                                Toast.LENGTH_SHORT).show();
                        break;

                    case SUCCESS:


                        if (isSearching) {
                            searchList.get(position).setOnWaitlist(true);
                        } else {
                            list.get(position).setOnWaitlist(true);
                        }

                        notifyItemChanged(position);

                        Toast.makeText(context,
                                resource.data.getMessage(),
                                Toast.LENGTH_LONG).show();

                        dialog.dismiss();
                        break;

                    case ERROR:

                        Toast.makeText(context,
                                resource.message,
                                Toast.LENGTH_LONG).show();
                        break;
                }

            });

        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

}