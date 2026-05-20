package com.genz.genztalks.activities.notification;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static java.security.AccessController.getContext;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.adapter.notificationAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.notificationData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.response.FollowResponse;
import com.genz.genztalks.model.response.NotificationResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.swipeDelete.SwipeToDeleteCallback;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class NotificationActivity extends BaseActivity  implements SocketListener {

    private MainViewModel viewModel;
    private ImageView back6, dots;
    private ProgressBar progressBar;
    private RecyclerView notiRecycler;

    private notificationAdapter notificationAdapter;
    private List<notificationData> notificationList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefresh;
    private boolean interactionLoaded = false;
    private boolean connectionLoaded = false;

    private  View notiShimmer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);
        setStatusBar(ContextCompat.getColor(this, R.color.auth_accent));
        getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.auth_bg_start));

        dots = findViewById(R.id.dots);
        back6 = findViewById(R.id.back6);
        notiRecycler = findViewById(R.id.notiRecycler);
        progressBar = findViewById(R.id.notiProgress);
        notiShimmer = findViewById(R.id.notiShimmer);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        back6.setOnClickListener(v -> onBackPressed());
        dots.setOnClickListener(v -> showDotsBottomSheet());

        SocketManager.getInstance().addListener(this);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        notiRecycler.setLayoutManager(new LinearLayoutManager(this));

        notificationAdapter = new notificationAdapter(notificationList, new notificationAdapter.OnFollowClickListener() {
            @Override
            public void onFollowClick(int userId, int position) {
                followUser(userId, position);
            }

            @Override
            public void onFollowAcceptClick(int followId, int position) {
                acceptFollowRequest(followId, position);
            }

            @Override
            public void onNotifyClick(int userId, int position) {
                callWaitlistNotify(userId, position);
            }
        });


        notiRecycler.setAdapter(notificationAdapter);

        SwipeToDeleteCallback swipeCallback = new SwipeToDeleteCallback(notificationAdapter, this);
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(swipeCallback);
        itemTouchHelper.attachToRecyclerView(notiRecycler);
        notificationAdapter.setNotificationDeleteListener(this::deleteNotification);

        swipeRefresh.setOnRefreshListener(() -> {
            refreshAllNotifications();
        });

        loadNotifications();
    }


    private void refreshAllNotifications() {

        swipeRefresh.setRefreshing(true);

        // Clear old data
        notificationList.clear();
        notificationAdapter.notifyDataSetChanged();

        interactionLoaded = false;
        connectionLoaded = false;

        // Remove old observers (VERY IMPORTANT)
        viewModel.interaction().removeObservers(this);
        viewModel.connections().removeObservers(this);

        // Reload APIs
        loadNotifications();
    }

    private void loadNotifications() {
        markAllNotifications();
        Noti_Interaction();
        Noti_Connections();
    }

//    @Override
//    protected void onResume() {
//        super.onResume();
//
//        refreshAllNotifications();
//    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SocketManager.getInstance().removeListener(this);
    }




    private void startShimmer(View root) {

        List<View> views = getAllChildren(root);

        for (View v : views) {
            if (v instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) v).startShimmer();
            }
        }
    }


    private List<View> getAllChildren(View v) {
        List<View> result = new ArrayList<>();

        if (!(v instanceof ViewGroup)) {
            result.add(v);
            return result;
        }

        ViewGroup vg = (ViewGroup) v;

        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            result.addAll(getAllChildren(child));
        }

        return result;
    }

    private void stopShimmer(View root) {
        List<View> views = getAllChildren(root);

        for (View v : views) {
            if (v instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) v).stopShimmer();
            }
        }
    }


    private void showNotiShimmer() {
        if (notiShimmer.getVisibility() != View.VISIBLE) {
            notiShimmer.setVisibility(View.VISIBLE);
            startShimmer(notiShimmer);
        }
        notiRecycler.setVisibility(View.GONE);
    }

    private void hideNotiShimmer() {
        stopShimmer(notiShimmer);
        notiShimmer.setVisibility(View.GONE);
        notiRecycler.setVisibility(View.VISIBLE);
    }


    private void markAllNotifications() {

        viewModel.markNotification().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    break;

                case SUCCESS:
                    Log.d("MARK_NOTIFICATION", "All notifications marked as read");
                    break;

                case ERROR:
                    Log.e("MARK_NOTIFICATION", "Error: " + resource.message);
                    break;
            }
        });
    }



    private void Noti_Interaction() {
        viewModel.interaction().observe(this, notificationResource -> {
            if (notificationResource == null) return;

            switch (notificationResource.status) {

                case LOADING:
                    if (!swipeRefresh.isRefreshing()) {
                        showNotiShimmer();
                    }
                    break;

                case SUCCESS:
                    NotificationResponse response = notificationResource.data;

                    if (response != null && response.getNotifications() != null) {

                        List<notificationData> filteredList = new ArrayList<>();

                        for (notificationData data : response.getNotifications()) {

                            String type = data.getType();

                            if (type != null &&
                                    (type.equalsIgnoreCase("waitlist")
                                            || type.equalsIgnoreCase("waitlist_user")
                                            || type.equalsIgnoreCase("waitlist_available"))) {
                                continue;
                            }

                            filteredList.add(data);
                        }

                        notificationList.addAll(filteredList);
                        sortNotificationsByDate();
                        notificationAdapter.notifyDataSetChanged();
                    }

                    interactionLoaded = true;
                    checkLoadingDone();
                    break;

                case ERROR:
                    interactionLoaded = true;
                    checkLoadingDone();
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(this,
                            notificationResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void Noti_Connections() {
        viewModel.connections().observe(this, notificationResource -> {
            if (notificationResource == null) return;

            switch (notificationResource.status) {

                case LOADING:
                    if (!swipeRefresh.isRefreshing()) {
                        showNotiShimmer();
                    }
                    break;

                case SUCCESS:
                    NotificationResponse response = notificationResource.data;

                    if (response != null && response.getNotifications() != null) {

                        List<notificationData> mergedList = notificationAdapter.mergeData(
                                response.getNotifications(),
                                response.getWaitlist()
                        );

                        notificationList.addAll(mergedList);
                        sortNotificationsByDate();
                        notificationAdapter.notifyDataSetChanged();
                    }

                    connectionLoaded = true;
                    checkLoadingDone();
                    break;

                case ERROR:
                    connectionLoaded = true;
                    checkLoadingDone();
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(this,
                            notificationResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void callWaitlistNotify(int userId, int position) {

        viewModel.waitlistNotify(userId).observe(this, resource -> {

            switch (resource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    if (resource.data != null) {

                        Toast.makeText(
                                this,
                                resource.data.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();

                        notificationList.remove(position);
                        notificationAdapter.notifyItemRemoved(position);
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            this,
                            resource.message,
                            Toast.LENGTH_SHORT
                    ).show();

                    break;
            }

        });
    }

    private void deleteAllNotifications() {
        progressBar.setVisibility(View.VISIBLE);

        viewModel.deleteAllNotification().observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case SUCCESS:
                    notificationList.clear();
                    notificationAdapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "All notifications deleted", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;
            }
        });
    }


    public void deleteNotification(int id, int position) {
        progressBar.setVisibility(View.VISIBLE);

        viewModel.deleteNotification(id).observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Notification deleted", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();

                    notificationAdapter.notifyItemChanged(position);
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;
            }
        });
    }

    private void acceptFollowRequest(int followId, int position) {

        Log.d("FOLLOW_ACCEPT", "followId: " + followId);

        if (followId <= 0) {
            Toast.makeText(this, "Invalid followId", Toast.LENGTH_SHORT).show();
            return;
        }

        notificationList.get(position).setFollowStatus("accepted");
        notificationAdapter.notifyItemChanged(position);

        viewModel.followAccept(followId).observe(this, resource -> {
            if (resource == null) return;

            switch (resource.status) {
                case SUCCESS:
                    Toast.makeText(this, "Follow request accepted", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    notificationList.get(position).setFollowStatus("pending");
                    notificationAdapter.notifyItemChanged(position);
                    break;
            }
        });
    }




    private void showDotsBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_noti_options, null);
        dialog.setContentView(view);

        View clickDelete = view.findViewById(R.id.clickDelete);

        clickDelete.setOnClickListener(v -> {
            dialog.dismiss();
            DeleteDialog();
        });

        dialog.show();
    }


    private void DeleteDialog() {

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.delete_dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);

            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog.getWindow().setDimAmount(0f);
        }

        dialog.setCancelable(true);

        dialog.findViewById(R.id.cancelbtn).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.cross).setOnClickListener(v -> dialog.dismiss());

        dialog.findViewById(R.id.deletebtn).setOnClickListener(v -> {
            dialog.dismiss();
            deleteAllNotifications();
        });

        dialog.show();
    }


    private void addUniqueNotifications(List<notificationData> newList) {

        for (notificationData newData : newList) {

            boolean alreadyExists = false;

            for (notificationData oldData : notificationList) {

                if (oldData.getDisplayUserId() == newData.getDisplayUserId()
                        && oldData.getType() != null
                        && newData.getType() != null
                        && oldData.getType().equalsIgnoreCase(newData.getType())) {

                    alreadyExists = true;
                    break;
                }
            }

            if (!alreadyExists) {
                notificationList.add(newData);
            }
        }
    }


    private void checkLoadingDone() {
        if (interactionLoaded && connectionLoaded) {
            hideNotiShimmer();
            swipeRefresh.setRefreshing(false);
        }
    }


    private void sortNotificationsByDate() {
        Collections.sort(notificationList, (a, b) -> {
            if (a.getCreatedAt() == null || b.getCreatedAt() == null) return 0;
            return b.getCreatedAt().compareTo(a.getCreatedAt()); // DESC
        });
    }

    private void followUser(int userId, int position) {

        // Optimistic UI update
        String status = notificationList.get(position).getFollowStatus();

        if (status == null || status.equalsIgnoreCase("null") || status.isEmpty()) {
            notificationList.get(position).setFollowStatus("pending");
        } else if (status.equalsIgnoreCase("pending")) {
            notificationList.get(position).setFollowStatus("accepted");
        }

        if ("accepted".equalsIgnoreCase(status)) {
            notificationList.get(position).setFollowStatus("following");
        } else {
            notificationList.get(position).setFollowStatus("pending");
        }

        notificationAdapter.notifyItemChanged(position);

        viewModel.follow(userId).observe(this, followResource -> {

            if (followResource == null) return;

            switch (followResource.status) {

                case SUCCESS:
                    notificationList.get(position).setFollowStatus("following");
                    notificationAdapter.notifyItemChanged(position);
                    break;

                case ERROR:
                    Toast.makeText(this, followResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    @Override
    public void onConnected() {

    }

    @Override
    public void onDisconnected() {

    }

    @Override
    public void onConnectError(String error) {

    }

    @Override
    public void onNewMessage(JSONObject data) {

    }

    @Override
    public void onUserStatus(JSONObject data) {

    }

    @Override
    public void onUserTyping(JSONObject data) {

    }

    @Override
    public void onMessageReadReceipt(JSONObject data) {

    }

    @Override
    public void onMessagesDelivered(JSONObject data) {

    }

    @Override
    public void onMessagesRead(JSONObject data) {

    }

    @Override
    public void onConversationRead(JSONObject data) {

    }

    @Override
    public void onIncomingCall(JSONObject data) {

    }

    @Override
    public void onCallAccepted(JSONObject data) {

    }

    @Override
    public void onCallRejected(JSONObject data) {

    }

    @Override
    public void onCallEnded(JSONObject data) {

    }

    @Override
    public void onCallBusy(JSONObject data) {

    }

    @Override
    public void onCallConnected(JSONObject data) {

    }

    @Override
    public void onCallFailed(JSONObject data) {

    }

    @Override
    public void onUnreadCountsSync(JSONObject data) {

    }

    @Override
    public void onCreatorAvailable(JSONObject data) {

    }

    @Override
    public void onCallOffer(JSONObject data) {

    }

    @Override
    public void onCallAnswer(JSONObject data) {

    }

    @Override
    public void onIceCandidate(JSONObject data) {

    }

    @Override
    public void onNotificationRemoved(JSONObject data) {

        if (data == null) return;

        int senderId = data.optInt("sender_id");
        String type = data.optString("type");

        runOnUiThread(() -> removeNotificationFromList(senderId, type));
    }



    private void removeNotificationFromList(int senderId, String type) {

        if (notificationList == null || notificationList.isEmpty()) return;

        if (type == null || !type.equalsIgnoreCase("follow_request")) return;

        for (int i = notificationList.size() - 1; i >= 0; i--) {

            notificationData item = notificationList.get(i);

            if (item == null) continue;

            if (item.getSenderId() != null
                    && item.getSenderId() == senderId
                    && item.getType() != null
                    && item.getType().equalsIgnoreCase("follow_request")) {

                notificationList.remove(i);
                notificationAdapter.notifyItemRemoved(i);

                Log.d("NOTI_REMOVE", "Removed at position: " + i);
            }
        }
    }
}
