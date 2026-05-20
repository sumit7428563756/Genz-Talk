package com.genz.genztalks.fragments;


import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.chat.ChatActivity;
import com.genz.genztalks.adapter.ConversationAdapter;
import com.genz.genztalks.adapter.SearchAdapter;
import com.genz.genztalks.adapter.chatSearchAdapter;
import com.genz.genztalks.model.data.conversationData;
import com.genz.genztalks.model.data.feedData;
import com.genz.genztalks.model.response.ConversationResponse;
import com.genz.genztalks.model.response.SearchResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.swipeDelete.SwipeToDeleteConversation;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ChatFragment extends Fragment {

     private RecyclerView recyclerConversation;
    private chatSearchAdapter searchAdapter;
    private ConversationAdapter adapter;

    private RecyclerView searchRecycler;

    private ImageView back;

    private TextInputEditText searchInput;

    private SwipeRefreshLayout swipeRefresh;

    private ProgressBar progressBar;

    private View chatShimmer;

    private ImageView search;

    private MaterialCardView searchCard;

    private boolean shouldRefresh = false;
     private List<conversationData> list = new ArrayList<>();

     private  MainViewModel viewModel;

    public ChatFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);
        back = view.findViewById(R.id.back);
        recyclerConversation = view.findViewById(R.id.chatRecycler);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        chatShimmer = view.findViewById(R.id.chatShimmer);
        progressBar =view.findViewById(R.id.chatProgress);
        searchCard = view.findViewById(R.id.searchCard);
        search = view.findViewById(R.id.search);
        shouldRefresh = true;
        back.setVisibility(View.GONE);

        recyclerConversation.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerConversation.setHasFixedSize(true);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        search.setOnClickListener(v -> {
            if (searchCard.getVisibility() == View.VISIBLE) {
                searchCard.setVisibility(View.GONE);
            } else {
                searchCard.setVisibility(View.VISIBLE);
            }
        });


        adapter = new ConversationAdapter(
                getContext(),
                list,
                SocketManager.getInstance().getConversationUnread(),
                data -> {

                    try {
                        JSONObject obj = new JSONObject();
                        obj.put("senderId", data.getPartnerId());
                        obj.put("messageId", 0);

                        SocketManager.getInstance().emit("message_read", obj);

                        SocketManager.getInstance()
                                .getConversationUnread()
                                .put(data.getPartnerId(), 0);

                        updateUnreadItem(data.getPartnerId());

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    Intent intent = new Intent(requireActivity(), ChatActivity.class);
                    intent.putExtra("receiverId", data.getPartnerId());
                    startActivity(intent);
                }
        );

        adapter.setOnConversationLongClickListener((data, position) -> {
            showChatOptionsDialog(data, position);
        });

        searchRecycler = view.findViewById(R.id.searchRecycler);
        searchInput = view.findViewById(R.id.searchInput);

        searchRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        searchAdapter = new chatSearchAdapter(getContext());
        searchRecycler.setAdapter(searchAdapter);

        recyclerConversation.setAdapter(adapter);



        observeConversation();

        swipeRefresh.setOnRefreshListener(() -> {

            getConversationUsers(false);

        });

        adapter.setConversationDeleteListener((partnerId, position) -> {

            viewModel.deleteConversation(partnerId).observe(getViewLifecycleOwner(), resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case SUCCESS:
                        if (resource.data != null && resource.data.isSuccess()) {

                            list.remove(position);
                            adapter.notifyItemRemoved(position);

                            Toast.makeText(getContext(), "Conversation deleted", Toast.LENGTH_SHORT).show();
                        }
                        break;

                    case ERROR:
                        Toast.makeText(getContext(), resource.message, Toast.LENGTH_SHORT).show();

                        // restore item if failed
                        adapter.notifyItemChanged(position);
                        recyclerConversation.post(() -> adapter.notifyItemChanged(position));

                        break;

                    case LOADING:
                        break;
                }
            });
        });


        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(
                new SwipeToDeleteConversation(adapter, requireContext())
        );
        itemTouchHelper.attachToRecyclerView(recyclerConversation);


        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                String query = s.toString().trim();

                if (query.isEmpty()) {

                    recyclerConversation.setVisibility(View.VISIBLE);
                    searchRecycler.setVisibility(View.GONE);

                } else {

                    recyclerConversation.setVisibility(View.GONE);
                    searchRecycler.setVisibility(View.VISIBLE);

                    getSearchUsers(query);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        getConversationUsers(true);
    }



    @Override
    public void onStart() {
        super.onStart();

        SocketManager.getInstance().addListener(socketListener);
    }

    @Override
    public void onStop() {
        super.onStop();

        SocketManager.getInstance().removeListener(socketListener);
    }


    private void updateUnreadItem(int partnerId) {
        int count = SocketManager.getInstance()
                .getConversationUnread()
                .getOrDefault(partnerId, 0);

        adapter.updateUnread(partnerId, count);
    }


    private void observeConversation() {

        viewModel.Conversation().observe(getViewLifecycleOwner(), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);

                    ConversationResponse response = resource.data;

                    if (response != null && response.getConversationData() != null) {
                        adapter.updateList(response.getConversationData());
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;
            }
        });
    }


    private void showChatOptionsDialog(conversationData data, int position) {

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.chat_dialog, null);

        TextView txtPin = view.findViewById(R.id.txtPin);
        TextView txtMute = view.findViewById(R.id.txtMute);
        TextView txtDelete = view.findViewById(R.id.txtDelete);
        TextView txtReport = view.findViewById(R.id.txtReport);

        if (data.getIsPinned() == 1) {
            txtPin.setText("Unpin");
        } else {
            txtPin.setText("Pin");
        }

        if (data.getIsMuted() == 1) {
            txtMute.setText("Unmute");
        } else {
            txtMute.setText("Mute");
        }

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(getContext())
                .setView(view)
                .create();

        dialog.show();

        // PIN
        txtPin.setOnClickListener(v -> {

            if (data.getIsPinned() == 1) {
                viewModel.unpinned(data.getPartnerId()).observe(getViewLifecycleOwner(), res -> {
                    if (res.status == Resource.Status.SUCCESS) {

                        data.setIsPinned(0);

                        List<conversationData> newList = new ArrayList<>(list);
                        adapter.updateList(newList);

                        Toast.makeText(getContext(), "Unpinned", Toast.LENGTH_SHORT).show();
                    }
                });

            } else {
                viewModel.pinned(data.getPartnerId()).observe(getViewLifecycleOwner(), res -> {
                    if (res.status == Resource.Status.SUCCESS) {

                        data.setIsPinned(1);

                        List<conversationData> newList = new ArrayList<>(list);
                        adapter.updateList(newList);

                        Toast.makeText(getContext(), "Pinned", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            dialog.dismiss();
        });

        txtMute.setOnClickListener(v -> {

            if (data.getIsMuted() == 1) {
                viewModel.unmute(data.getPartnerId()).observe(getViewLifecycleOwner(), res -> {
                    if (res.status == Resource.Status.SUCCESS) {

                        data.setIsMuted(0);
                        adapter.notifyItemChanged(position);

                        Toast.makeText(getContext(), "Unmuted", Toast.LENGTH_SHORT).show();
                    }
                });

            } else {
                viewModel.mute(data.getPartnerId()).observe(getViewLifecycleOwner(), res -> {
                    if (res.status == Resource.Status.SUCCESS) {

                        data.setIsMuted(1);
                        adapter.notifyItemChanged(position);

                        Toast.makeText(getContext(), "Muted", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            dialog.dismiss();
        });

        txtReport.setOnClickListener(v -> {
            showReportDialog(data.getPartnerId());
            dialog.dismiss();
        });

        // DELETE
        txtDelete.setOnClickListener(v -> {
            viewModel.deleteConversation(data.getPartnerId())
                    .observe(getViewLifecycleOwner(), res -> {

                        if (res.status == Resource.Status.SUCCESS) {
                            list.remove(position);
                            adapter.notifyItemRemoved(position);
                            Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                        }
                    });

            dialog.dismiss();
        });
    }



    private void showReportDialog(int userId) {

        android.app.AlertDialog.Builder builder =
                new android.app.AlertDialog.Builder(requireContext());

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_report_reason, null);

        builder.setView(view);

        EditText reasonEdit = view.findViewById(R.id.reasonEdit);
        View confirmBtn = view.findViewById(R.id.confirmBtn);

        android.app.AlertDialog dialog = builder.create();
        dialog.show();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().getDecorView().setPadding(0, 0, 0, 0);
        }

        confirmBtn.setOnClickListener(v -> {

            String reason = reasonEdit.getText().toString().trim();

            if (reason.isEmpty()) {
                reasonEdit.setError("Enter reason");
                return;
            }

            dialog.dismiss();

            reportUser(userId, reason);

        });
    }


    private void reportUser(int userId, String reason) {

        viewModel.Report(userId, reason)
                .observe(getViewLifecycleOwner(), res -> {

                    if (res == null) return;

                    switch (res.status) {

                        case LOADING:
                            progressBar.setVisibility(View.VISIBLE);
                            break;

                        case SUCCESS:
                            progressBar.setVisibility(View.GONE);
                                Toast.makeText(getContext(), "User Reported", Toast.LENGTH_SHORT).show();

                            break;

                        case ERROR:
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(getContext(), res.message, Toast.LENGTH_SHORT).show();
                            break;
                    }
                });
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


    private void showShimmer() {
        chatShimmer.setVisibility(View.VISIBLE);
        swipeRefresh.setVisibility(View.GONE);
        startShimmer(chatShimmer);
    }

    private void hideShimmer() {
        stopShimmer(chatShimmer);
        chatShimmer.setVisibility(View.GONE);
        swipeRefresh.setVisibility(View.VISIBLE);
    }


    private void getConversationUsers(boolean isSilent) {

        if (!isSilent) {
            showShimmer();
        }

//        viewModel.Conversation().removeObservers(getViewLifecycleOwner());

        viewModel.Conversation().observe(getViewLifecycleOwner(), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:


                    hideShimmer();
                    swipeRefresh.setRefreshing(false);
                    ConversationResponse response = resource.data;

                    if (response != null && response.getConversationData() != null) {
                        adapter.updateList(response.getConversationData());
                    } else {
                        Toast.makeText(getContext(), "No chats found", Toast.LENGTH_SHORT).show();
                    }
                    break;

                case ERROR:
                    hideShimmer();
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(getContext(), resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
//                    if (!isSilent && !swipeRefresh.isRefreshing()) {
//                        startShimmer(chatShimmer);
//                    }
                    break;
            }
        });
    }


    private void getSearchUsers(String q) {

        viewModel.getSearch(q, 20).observe(getViewLifecycleOwner(), searchResource -> {

            if (searchResource == null) return;

            switch (searchResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    SearchResponse response = searchResource.data;

                    if (response != null && response.getUsers() != null) {

                        searchAdapter.setData(response.getUsers());

                    } else {
                        searchAdapter.setData(null);
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(getContext(),
                            searchResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private final SocketListener socketListener = new SocketListener() {

        @Override
        public void onUnreadCountsSync(JSONObject data) {
            requireActivity().runOnUiThread(() -> {
                adapter.notifyDataSetChanged();
            });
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
            requireActivity().runOnUiThread(() -> {
                int senderId = data.optInt("sender_id");
                int currentCount = SocketManager.getInstance()
                        .getConversationUnread()
                        .getOrDefault(senderId, 0) + 1;

                SocketManager.getInstance()
                        .getConversationUnread()
                        .put(senderId, currentCount);

                adapter.updateUnread(senderId, currentCount);
            });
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
            requireActivity().runOnUiThread(() -> {
                int partnerId = data.optInt("partner_id");
                updateUnreadItem(partnerId);
            });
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

    };
}
