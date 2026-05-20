package com.genz.genztalks.activities.chat;

import static androidx.activity.result.ActivityResultCallerKt.registerForActivityResult;

import static okhttp3.internal.concurrent.TaskLoggerKt.formatDuration;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.call.AudioCallActivity;
import com.genz.genztalks.activities.call.ChatCallActivity;
import com.genz.genztalks.activities.call.IncomingCallActivity;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.adapter.ChatAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.helper.UnreadState;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.chatData;
import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ChatHistoryResponse;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.model.response.postResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.VoiceRecorder;
import com.genz.genztalks.utils.local.MessageType;
import com.genz.genztalks.utils.socket.ChatMessage;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.socket.UnreadManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class  ChatActivity extends BaseActivity implements SocketListener {

    private RecyclerView chatRecyclerView;
    private EditText editMessage;
    private ImageView profileimg;

    private ProgressBar progressBar;
    private boolean isCallClicked = false;

    private int totalExpected = 0;
    private int loadedCount = 0;

    private VoiceRecorder voiceRecorder;
    private Handler timerHandler = new Handler();
    private int seconds = 0;
    private TextView timerView;
    private boolean isRecording = false;

    private TextView txt;

    private boolean isUserBlocked = false;

    private int currentChatUserId;
    private View layoutSend, layoutadd;

    private MainViewModel viewModel;
    private ChatAdapter chatAdapter;

    private final ArrayList<ChatMessage> chatList = new ArrayList<>();

    private Uri cameraImageUri;
    private int receiverId;

    private ImageView back, call;

    private LinearLayout photos, videos, camera, audio;


    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        sendChatMessage(MessageType.IMAGE, null, uri, null);
                    }
                }
            });


    private final ActivityResultLauncher<Intent> videoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        sendChatMessage(MessageType.VIDEO, null, uri, null);
                    }
                }
            });


    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && cameraImageUri != null) {
                    sendChatMessage(MessageType.IMAGE, null, cameraImageUri, null);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.acitvity_chat2);
        setStatusBar(ContextCompat.getColor(this, R.color.auth_accent));
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.auth_bg_start));



        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        receiverId = getIntent().getIntExtra("receiverId", -1);
        currentChatUserId = receiverId;

        if (!isValidReceiver()) {
            disableUserUI();
        }

        initViews();
        setupRecyclerView();
        setupClicks();
        getUserProfile(false);
        loadChatHistory();
        markChatAsRead();


        back.setOnClickListener(v -> onBackPressed());
    }

    private boolean isValidReceiver() {
        return receiverId != -1;
    }

    private void disableUserUI() {

        call.setEnabled(false);
        call.setAlpha(0.4f);

        profileimg.setEnabled(false);
        profileimg.setAlpha(0.5f);

        txt.setEnabled(false);
        txt.setAlpha(0.5f);
    }

    @Override
    protected void onStart() {
        super.onStart();
        SocketManager.getInstance().addListener(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
//        SocketManager.getInstance().addListener(null);

        SocketManager.getInstance().removeListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        markChatAsRead();

        getUserProfile(true);
    }


    private void initViews() {
        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        editMessage = findViewById(R.id.editMessage);
        txt = findViewById(R.id.txt);
        progressBar = findViewById(R.id.Progressbar);
        profileimg = findViewById(R.id.profileimg);
        layoutSend = findViewById(R.id.layoutSend);
        layoutadd = findViewById(R.id.layoutadd);
        back = findViewById(R.id.back7);
        call = findViewById(R.id.call);

//        call.setOnClickListener(view -> {
//            Intent intent = new Intent(this, ChatCallActivity.class);
//            intent.putExtra("USER_ID", receiverId);
//            startActivity(intent);
//        });

        call.setOnClickListener(view -> {

            if (!isValidReceiver()) {
                Toast.makeText(this, "User not available", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isUserBlocked) {
                Toast.makeText(this, "User is blocked, you can't call", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isCallClicked) return;

            isCallClicked = true;


            call.setEnabled(false);
            call.setAlpha(0.5f);

            Intent intent = new Intent(this, ChatCallActivity.class);
            intent.putExtra("USER_ID", receiverId);
            startActivity(intent);


            call.postDelayed(() -> {
                isCallClicked = false;
                call.setEnabled(true);
                call.setAlpha(1f);
            }, 1000);
        });

        profileimg.setOnClickListener(view -> {

            if (!isValidReceiver()) {
                Toast.makeText(this, "User not available", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, UserProfileActivity.class);
            intent.putExtra("USER_ID", receiverId);
            startActivity(intent);
        });

        txt.setOnClickListener(view -> {

            if (!isValidReceiver()) {
                Toast.makeText(this, "User not available", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, UserProfileActivity.class);
            intent.putExtra("USER_ID", receiverId);
            startActivity(intent);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
//        SocketManager.getInstance().addListener(null);

        SocketManager.getInstance().removeListener(this);
    }

    private void setupRecyclerView() {

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        layoutManager.setReverseLayout(false);

        chatRecyclerView.setLayoutManager(layoutManager);
        chatRecyclerView.setHasFixedSize(true);
        chatRecyclerView.setItemAnimator(null);
        chatRecyclerView.setNestedScrollingEnabled(false);
        chatRecyclerView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        chatRecyclerView.addOnLayoutChangeListener((v, left, top, right, bottom,
                                                    oldLeft, oldTop, oldRight, oldBottom) -> {

            if (bottom < oldBottom) {
                chatRecyclerView.postDelayed(() -> {
                    if (chatAdapter != null && chatAdapter.getItemCount() > 0) {
                        safeScrollToBottom();
                    }
                }, 100);
            }
        });

        chatAdapter = new ChatAdapter(new ChatAdapter.ChatClickListener() {
            @Override
            public void onMediaClick(ChatMessage message) {

            }

            @Override
            public void onAudioClick(ChatMessage message) {

            }

            @Override
            public void onLocationClick(ChatMessage message) {
                if (message.getExtra() != null) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(message.getExtra()));
                    startActivity(intent);
                }
            }

            @Override
            public void onContactClick(ChatMessage message) {

            }

            @Override
            public void onMessageLongClick(ChatMessage message) {
                DeleteDialog(message);
            }

            @Override
            public void onCopyMessage(ChatMessage message) {
                showTextMessageDialog(message);
            }

            @Override
            public void onIncomingCallClick(ChatMessage message) {
                openIncomingCallScreen(message);
            }
        }
        );


        chatRecyclerView.setAdapter(chatAdapter);


        chatAdapter.submitList(new ArrayList<>(chatList));


    }


    private void showTextMessageDialog(ChatMessage message) {

        Dialog dialog = new Dialog(this);

        dialog.setContentView(R.layout.chat_long_press);

        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(Color.TRANSPARENT)
            );

            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );

            dialog.getWindow().setGravity(Gravity.CENTER);
        }

        dialog.setCancelable(true);

        ImageView cross = dialog.findViewById(R.id.cross);

        MaterialButton copyBtn = dialog.findViewById(R.id.copybtn);

        MaterialButton deleteBtn = dialog.findViewById(R.id.deletebtn);

        cross.setOnClickListener(v -> dialog.dismiss());

        copyBtn.setOnClickListener(v -> {

            dialog.dismiss();

            copyMessage(message.getText());
        });

        deleteBtn.setOnClickListener(v -> {

            dialog.dismiss();

            deleteMessage(message);
        });

        dialog.show();
    }


    private void copyMessage(String text) {

        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clip = ClipData.newPlainText("message", text);

        clipboard.setPrimaryClip(clip);

        Toast.makeText(
                this,
                "Message copied",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void markChatAsRead() {

        observeResourceOnce(viewModel.markChat(receiverId), response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    break;

                case SUCCESS:
                    Log.d("MARK_CHAT", "Chat marked as read");

                    break;

                case ERROR:
                    Log.e("MARK_CHAT", "Error: " + response.message);
                    break;
            }
        });
    }

    private void getUserProfile(boolean isSilent) {

        observeResourceOnce(viewModel.getUserProfile(receiverId), profileResponseResource -> {
            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    if (!isSilent) {
                        progressBar.setVisibility(View.VISIBLE);
                        chatRecyclerView.setVisibility(View.GONE);
                    }
                    break;

                case SUCCESS:
                    if (!isSilent) {
                        progressBar.setVisibility(View.GONE);
                        chatRecyclerView.setVisibility(View.VISIBLE);
                    }

                    ProfileResponse response = profileResponseResource.data;
                    if (response == null || response.getUserProfile() == null) return;

                    profileData data = response.getUserProfile();

                    // set name
                    txt.setText(data.getFullName());

                    isUserBlocked = data.getBlocked();

                    String avatar = data.getAvatarUrl();

                    if (avatar != null && !avatar.isEmpty()) {

                        String imageUrl = ApiConstants.IMAGE_BASE_URL + avatar;

                        Glide.with(ChatActivity.this)
                                .load(imageUrl)
                                .placeholder(R.drawable.logo)
                                .error(R.drawable.logo)
                                .into(profileimg);

                    } else {
                        profileimg.setImageResource(R.drawable.logo);
                    }


                    break;


                case ERROR:
                    if (!isSilent) {
                        progressBar.setVisibility(View.GONE);
                        chatRecyclerView.setVisibility(View.GONE);
                        Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        });
    }


    private void DeleteDialog(ChatMessage message) {

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.chat_delete_dialog);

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
            deleteMessage(message);
        });

        dialog.show();
    }


    private void deleteMessage(ChatMessage message) {

        observeResourceOnce(viewModel.chatDelete(message.getMessageId()), response -> {

                    if (response == null) return;

                    switch (response.status) {

                        case LOADING:
                            break;

                        case SUCCESS:
                            removeMessageFromList(message);
                            break;

                        case ERROR:
                            Toast.makeText(this,
                                    response.message,
                                    Toast.LENGTH_SHORT).show();
                            break;
                    }
                });
    }

    private void removeMessageFromList(ChatMessage message) {

        for (int i = 0; i < chatList.size(); i++) {

            if (chatList.get(i).getMessageId() == message.getMessageId()) {

                chatList.remove(i);

                // check previous item if DATE and next item not same date
                if (i > 0 && chatList.get(i - 1).getType() == MessageType.DATE) {

                    boolean removeDate = true;

                    if (i < chatList.size()) {

                        ChatMessage next = chatList.get(i);

                        if (formatDate(next.getTime())
                                .equals(chatList.get(i - 1).getText())) {

                            removeDate = false;
                        }
                    }

                    if (removeDate) {
                        chatList.remove(i - 1);
                    }
                }

                break;
            }
        }

        submitChatList(false);
    }

    private void loadChatHistory() {

        int myId = SharedPref.getInstance(this).getUser().getId();

        observeResourceOnce(viewModel.chatHistory(receiverId), response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (response.data == null || response.data.getChatData() == null) return;

                    List<chatData> apiList = response.data.getChatData();

                    List<ChatMessage> tempList = new ArrayList<>();

                    final int totalSize = apiList.size();
                    final int[] completed = {0};

                    for (chatData msg : apiList) {

                        boolean isSender = msg.getSenderId() != null &&
                                msg.getSenderId() == myId;

                        MessageType type = resolveMessageType(msg.getType());
                        String createdAt = msg.getCreatedAt();


                        final boolean finalIsSender = isSender;
                        final String finalCreatedAt = createdAt;
                        final int finalMsgId = msg.getId();

                        if (type != MessageType.POST && type != MessageType.PROFILE) {

                            tempList.add(buildNormalMessage(msg, finalIsSender, type, finalCreatedAt));
                            completed[0]++;

                            if (completed[0] == totalSize) {
                                finalSubmit(tempList);
                            }

                            continue;
                        }

                        if (type == MessageType.POST) {

                            int postId = Integer.parseInt(msg.getContent());
                            final int finalPostId = postId;

                            LiveData<Resource<postResponse>> liveData = viewModel.Posts(finalPostId);

                            Observer<Resource<?>> observer = new Observer<Resource<?>>() {
                                @Override
                                public void onChanged(Resource<?> res) {

                                    if (res == null) return;

                                    if (res.status == Resource.Status.LOADING) return;

                                    tempList.add(buildPostMessage(res, finalIsSender, finalMsgId, finalCreatedAt));
                                    completed[0]++;

                                    if (completed[0] == totalSize) {
                                        finalSubmit(tempList);
                                    }


                                    liveData.removeObserver(this);
                                }
                            };

                            liveData.observe(this, observer);
                        }

                        else if (type == MessageType.PROFILE) {

                            int profileId = 0;
                            try {
                                JSONObject obj = new JSONObject(msg.getContent());
                                profileId = obj.optInt("shared_id");
                            } catch (Exception ignored) {}

                            final int finalProfileId = profileId;

                            LiveData<Resource<ProfileResponse>> liveData =
                                    viewModel.getUserProfile(finalProfileId);

                            Observer<Resource<ProfileResponse>> observer =
                                    new Observer<Resource<ProfileResponse>>() {
                                        @Override
                                        public void onChanged(Resource<ProfileResponse> res) {

                                            if (res == null) return;

                                            if (res.status == Resource.Status.LOADING) return;

                                            tempList.add(buildProfileMessage(res, finalIsSender, finalMsgId, finalCreatedAt));
                                            completed[0]++;

                                            if (completed[0] == totalSize) {
                                                finalSubmit(tempList);
                                            }


                                            liveData.removeObserver(this);
                                        }
                                    };

                            liveData.observe(this, observer);
                        }
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void finalSubmit(List<ChatMessage> tempList) {


        Collections.sort(tempList, (a, b) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                Date d1 = sdf.parse(a.getTime());
                Date d2 = sdf.parse(b.getTime());
                return d1.compareTo(d2);
            } catch (Exception e) {
                return 0;
            }
        });

        chatList.clear();

        for (ChatMessage msg : tempList) {
            addMessageWithDate(msg);
        }

//        chatAdapter.submitList(new ArrayList<>(chatList));
//        scrollToBottomSmooth();

        submitChatList(true);
    }


    private ChatMessage buildNormalMessage(chatData msg,
                                           boolean isSender,
                                           MessageType type,
                                           String createdAt) {

        String content = msg.getContent();
        String mediaUrl = null;
        String thumbnail = null;
        String duration = null;

        try {

            if (type == MessageType.IMAGE) {

                mediaUrl = content;

                if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                    mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                }
            }

            if (type == MessageType.CALL_LOG) {
                return new ChatMessage(
                        isSender,
                        content,   // JSON
                        null,
                        null,
                        null,
                        createdAt,
                        MessageType.CALL_LOG,
                        null,
                        msg.getId(),
                        "delivered"
                );
            }

            if (type == MessageType.VIDEO) {

                JSONObject obj = new JSONObject(content);

                mediaUrl = obj.optString("url");
                thumbnail = obj.optString("thumbnail");

                if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                    mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                }

                if (thumbnail != null && !thumbnail.startsWith("http")) {
                    thumbnail = ApiConstants.IMAGE_BASE_URL + thumbnail;
                }

            } else if (type == MessageType.AUDIO) {

                if (content != null && content.startsWith("{")) {

                    JSONObject obj = new JSONObject(content);

                    mediaUrl = obj.optString("url");
                    duration = obj.optString("duration");

                } else {
                    mediaUrl = content;
                }

                if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                    mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ChatMessage(
                isSender,
                type == MessageType.TEXT ? content : null,
                type != MessageType.TEXT ? mediaUrl : null,
                thumbnail,
                null,
                createdAt,
                type,
                duration,
                msg.getId(),
                "delivered"
        );
    }

    private MessageType resolveMessageType(String rawType) {

        if (rawType == null) return MessageType.TEXT;

        if (rawType.equalsIgnoreCase("call_log")) {
            return MessageType.CALL_LOG;
        }

        if (rawType.equalsIgnoreCase("profile_share")) {
            return MessageType.PROFILE;
        } else if (rawType.equalsIgnoreCase("post")) {
            return MessageType.POST;
        }

        try {
            return MessageType.valueOf(rawType.toUpperCase());
        } catch (Exception e) {
            return MessageType.TEXT;
        }
    }


    private <T> void observeOnce(LiveData<T> liveData, Observer<T> observer) {
        liveData.observe(this, new Observer<T>() {
            @Override
            public void onChanged(T t) {
                observer.onChanged(t);
                liveData.removeObserver(this);
            }
        });
    }

    private <T> void observeResourceOnce(LiveData<Resource<T>> liveData, Observer<Resource<T>> observer) {
        liveData.observe(this, new Observer<Resource<T>>() {
            @Override
            public void onChanged(Resource<T> resource) {
                observer.onChanged(resource);
                if (resource != null && resource.status != Resource.Status.LOADING) {
                    liveData.removeObserver(this);
                }
            }
        });
    }




    private void setupClicks() {

        layoutSend.setOnClickListener(v -> {
            String message = editMessage.getText().toString().trim();

            if (!message.isEmpty()) {
                sendChatMessage(MessageType.TEXT, message, null, null);
                editMessage.setText("");
            }
        });

        layoutadd.setOnClickListener(v -> openBottomSheet());
    }

    private void openBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.item_chat_resource, null);

        photos = view.findViewById(R.id.layoutPhotos);
        videos = view.findViewById(R.id.layoutVideos);
        camera = view.findViewById(R.id.layoutCamera);
        audio = view.findViewById(R.id.layoutAudio);

        photos.setOnClickListener(v -> {
            dialog.dismiss();
            openGallery();
        });

        videos.setOnClickListener(v -> {
            dialog.dismiss();
            openVideoPicker();
        });

        camera.setOnClickListener(v -> {
            dialog.dismiss();
            openCameraSafe();
        });


        audio.setOnClickListener(v -> {
            dialog.dismiss();
            sendVoiceMessage();
        });

        dialog.setContentView(view);
        dialog.show();
    }


    private void sendChatMessage(MessageType type, String text, Uri mediaUri, String extraData) {

        ChatMessage localMessage = new ChatMessage(
                true,
                text,
                null,          // mediaUrl
                null,          // thumbnail
                mediaUri,      // localUri
                getCurrentTime(),
                type,
                extraData,
                (int) (System.currentTimeMillis() % Integer.MAX_VALUE),
                "sending"
        );

        addMessageWithDate(localMessage);
        submitChatList(true);


        sendToServer(type, text, mediaUri, extraData, localMessage);
    }


    private void sendToServer(MessageType type,
                              String text,
                              Uri mediaUri,
                              String extraData,
                              ChatMessage localMessage) {

        String content = "";
        String apiType = type.name().toLowerCase();

        switch (type) {

            case TEXT:
                content = text;
                break;

            case IMAGE:
            case VIDEO:
                content = text != null ? text : "";
                break;

            case PROFILE:
                content = text;
                break;


            case AUDIO:
                content = "";
                break;

            case POST:
                content = text != null ? text : "";
                break;
        }

        Log.d("UPLOAD_DEBUG", "ReceiverId: " + receiverId);
        Log.d("UPLOAD_DEBUG", "Content: " + content);
        Log.d("UPLOAD_DEBUG", "Type: " + type);

        observeResourceOnce(viewModel.sendMessage(receiverId, content, apiType, mediaUri), response -> {

                    if (response == null) return;

                    switch (response.status) {
                        case LOADING:
                            localMessage.setStatus("sending");
                            break;

                        case SUCCESS:
                            localMessage.setStatus("sent");
                            break;

                        case ERROR:
                            localMessage.setStatus("failed");
                            Toast.makeText(this,
                                    response.message,
                                    Toast.LENGTH_SHORT).show();
                            break;
                    }

                    submitChatList(true);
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

        runOnUiThread(() -> {

            try {
                int msgId = data.getInt("id");

                if (isMessageAlreadyExists(msgId)) return;

                int senderId = data.getInt("sender_id");
                String typeStr = data.getString("type");
                String content = data.getString("content");

                String createdAt = data.optString("created_at", getCurrentTime());

                int myId = SharedPref.getInstance(this).getUser().getId();
                boolean isSender = senderId == myId;

                MessageType type;


                if (typeStr.equalsIgnoreCase("call_log")) {

                    ChatMessage message = new ChatMessage(
                            isSender,
                            content,
                            null,
                            null,
                            null,
                            createdAt,
                            MessageType.CALL_LOG,
                            null,
                            msgId,
                            "delivered"
                    );

                    addMessageWithDate(message);
//                    chatAdapter.submitList(new ArrayList<>(chatList));
//                    scrollToBottomSmooth();

                    chatAdapter.submitList(new ArrayList<>(chatList), () -> {
                        chatRecyclerView.post(() -> {
                            safeScrollToBottom();
                        });
                    });

                    return;
                }

                if (typeStr.equalsIgnoreCase("profile_share")) {
                    type = MessageType.PROFILE;
                } else if (typeStr.equalsIgnoreCase("post")) {
                    type = MessageType.POST;
                } else {
                    type = MessageType.valueOf(typeStr.toUpperCase());
                }


                String mediaUrl = null;

                if (type == MessageType.IMAGE || type == MessageType.VIDEO) {
                    mediaUrl = content;

                    if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                        mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                    }
                }

                if (type == MessageType.POST) {

                    ChatMessage placeholder = new ChatMessage(
                            isSender,
                            "Loading post...",
                            null,
                            null,
                            null,
                            createdAt,
                            MessageType.POST,
                            null,
                            msgId,
                            "loading"
                    );

                    addMessageWithDate(placeholder);
//                    chatAdapter.submitList(new ArrayList<>(chatList));
//                    scrollToBottomSmooth();

                    chatAdapter.submitList(new ArrayList<>(chatList), () -> {
                        chatRecyclerView.post(() -> {
                            safeScrollToBottom();
                        });
                    });

                    int postId = Integer.parseInt(content);

                    loadSinglePostSocket(postId, isSender, msgId, createdAt);

                    return;
                }else if (type == MessageType.PROFILE) {

                    ChatMessage placeholder = new ChatMessage(
                            isSender,
                            "Loading profile...",
                            null,
                            null,
                            null,
                            createdAt,
                            MessageType.PROFILE,
                            null,
                            msgId,
                            "loading"
                    );

                    addMessageWithDate(placeholder);
//                    chatAdapter.submitList(new ArrayList<>(chatList));
//                    scrollToBottomSmooth();

                    chatAdapter.submitList(new ArrayList<>(chatList), () -> {
                        chatRecyclerView.post(() -> {
                            safeScrollToBottom();
                        });
                    });

                    JSONObject obj = new JSONObject(content);
                    int profileId = obj.getInt("shared_id");

                    loadSharedProfileSocket(profileId, isSender, msgId, createdAt);

                    return;
                } else if (type == MessageType.AUDIO) {

                    String audioUrl;
                    String duration = null;

                    if (content != null && content.trim().startsWith("{")) {

                        JSONObject obj = new JSONObject(content);
                        audioUrl = obj.optString("url");
                        duration = obj.optString("duration");

                    } else {
                        audioUrl = content;
                    }

                    if (audioUrl != null && !audioUrl.startsWith("http")) {
                        audioUrl = ApiConstants.IMAGE_BASE_URL + audioUrl;
                    }

                    ChatMessage message = new ChatMessage(
                            isSender,
                            null,
                            audioUrl,
                            null,
                            null,
                            createdAt,
                            MessageType.AUDIO,
                            duration,
                            msgId,
                            "delivered"
                    );

                    addMessageWithDate(message);
//                    chatAdapter.submitList(new ArrayList<>(chatList));
//                    scrollToBottomSmooth();

                    chatAdapter.submitList(new ArrayList<>(chatList), () -> {
                        chatRecyclerView.post(() -> {
                            safeScrollToBottom();
                        });
                    });

                } else {

                    ChatMessage message = new ChatMessage(
                            isSender,
                            type == MessageType.TEXT ? content : null,
                            mediaUrl,
                            null,
                            null,
                            createdAt,
                            type,
                            null,
                            msgId,
                            "delivered"
                    );

//                    chatList.add(message);
//
//                    Collections.sort(chatList, (a, b) -> a.getTime().compareTo(b.getTime()));
//
//                    List<ChatMessage> finalList = new ArrayList<>();
//                    for (ChatMessage m : chatList) {
//                        addMessageWithDate(m);
//                    }

                    addMessageWithDate(message);

//                    chatAdapter.submitList(new ArrayList<>(chatList));
//                    scrollToBottomSmooth();

                    chatAdapter.submitList(new ArrayList<>(chatList), () -> {
                        chatRecyclerView.post(() -> {
                            safeScrollToBottom();
                        } );
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }


    private void loadSharedProfileSocket(int userId,
                                         boolean isSender,
                                         int messageId,
                                         String createdAt) {

        progressBar.setVisibility(View.VISIBLE);

        observeResourceOnce(viewModel.getUserProfile(userId), response -> {

            if (response == null) return;


            if (response.status == Resource.Status.LOADING) return;

            ChatMessage message;

            if (response.status == Resource.Status.SUCCESS &&
                    response.data != null &&
                    response.data.getUserProfile() != null) {

                profileData profile = response.data.getUserProfile();

                String avatar = profile.getAvatarUrl();

                if (avatar != null && !avatar.startsWith("http")) {
                    avatar = ApiConstants.IMAGE_BASE_URL + avatar;
                }

                message = new ChatMessage(
                        isSender,
                        profile.getFullName(),
                        avatar,
                        null,
                        null,
                        createdAt,
                        MessageType.PROFILE,
                        String.valueOf(userId),
                        messageId,
                        "delivered"
                );

            } else {
                message = new ChatMessage(
                        isSender,
                        "Profile unavailable",
                        null,
                        null,
                        null,
                        createdAt,
                        MessageType.TEXT,
                        null,
                        messageId,
                        "delivered"
                );
            }


            replaceMessage(message);
            scrollToBottomSmooth();
        });
    }


    private ChatMessage buildPostMessage(Resource<?> response,
                                         boolean isSender,
                                         int messageId,
                                         String createdAt) {

        if (response != null &&
                response.status == Resource.Status.SUCCESS &&
                response.data != null) {

            postData post = ((com.genz.genztalks.model.response.postResponse) response.data).getPostData();

            if (post != null) {

                String mediaUrl = null;
                String thumbnail = null;

                if (post.getMediaUrl() != null && !post.getMediaUrl().isEmpty()) {
                    MediaData media = post.getMediaUrl().get(0);
                    mediaUrl = media.getUrl();

                    if (media.getThumbnail() != null) {
                        thumbnail = ApiConstants.IMAGE_BASE_URL + media.getThumbnail();
                    }
                }

                if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                    mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                }

                String avatar = post.getAvatarUrl();
                if (avatar != null && !avatar.startsWith("http")) {
                    avatar = ApiConstants.IMAGE_BASE_URL + avatar;
                }

                return new ChatMessage(
                        isSender,
                        post.getFullName(),
                        mediaUrl,
                        thumbnail,
                        null,
                        createdAt,
                        MessageType.POST,
                        avatar,
                        messageId,
                        "delivered"
                );
            }
        }


        return new ChatMessage(
                isSender,
                "Post unavailable",
                null,
                null,
                null,
                createdAt,
                MessageType.TEXT,
                null,
                messageId,
                "delivered"
        );
    }


    private ChatMessage buildProfileMessage(Resource<?> response,
                                            boolean isSender,
                                            int messageId,
                                            String createdAt) {

        if (response != null &&
                response.status == Resource.Status.SUCCESS &&
                response.data != null) {

            ProfileResponse res = (ProfileResponse) response.data;

            if (res.getUserProfile() != null) {

                profileData profile = res.getUserProfile();

                String avatar = profile.getAvatarUrl();

                if (avatar != null && !avatar.startsWith("http")) {
                    avatar = ApiConstants.IMAGE_BASE_URL + avatar;
                }

                return new ChatMessage(
                        isSender,
                        profile.getFullName(),
                        avatar,
                        null,
                        null,
                        createdAt,
                        MessageType.PROFILE,
                        String.valueOf(profile.getId()),
                        messageId,
                        "delivered"
                );
            }
        }

        return new ChatMessage(
                isSender,
                "Profile unavailable",
                null,
                null,
                null,
                createdAt,
                MessageType.TEXT,
                null,
                messageId,
                "delivered"
        );
    }


    private void loadSinglePostSocket(int postId,
                                      boolean isSender,
                                      int messageId,
                                      String createdAt) {

        progressBar.setVisibility(View.VISIBLE);

        observeResourceOnce(viewModel.Posts(postId), response -> {

            if (response == null) return;

            if (response.status == Resource.Status.LOADING) return;


            ChatMessage message;

            if (response.status == Resource.Status.SUCCESS &&
                    response.data != null &&
                    response.data.getPostData() != null) {

                postData post = response.data.getPostData();

                String mediaUrl = null;
                String thumbnail = null;

                if (post.getMediaUrl() != null && !post.getMediaUrl().isEmpty()) {
                    MediaData media = post.getMediaUrl().get(0);
                    mediaUrl = media.getUrl();

                    if (media.getThumbnail() != null) {
                        thumbnail = ApiConstants.IMAGE_BASE_URL + media.getThumbnail();
                    }
                }

                if (mediaUrl != null && !mediaUrl.startsWith("http")) {
                    mediaUrl = ApiConstants.IMAGE_BASE_URL + mediaUrl;
                }

                String avatar = post.getAvatarUrl();

                if (avatar != null && !avatar.startsWith("http")) {
                    avatar = ApiConstants.IMAGE_BASE_URL + avatar;
                }

                message = new ChatMessage(
                        isSender,
                        post.getFullName(),
                        mediaUrl,
                        thumbnail,
                        null,
                        createdAt,
                        MessageType.POST,
                        avatar,
                        messageId,
                        "delivered"
                );

            } else {
                message = new ChatMessage(
                        isSender,
                        "Post unavailable",
                        null,
                        null,
                        null,
                        createdAt,
                        MessageType.TEXT,
                        null,
                        messageId,
                        "delivered"
                );
            }


            replaceMessage(message);
            scrollToBottomSmooth();
        });
    }


    private void replaceMessage(ChatMessage newMsg) {
        for (int i = 0; i < chatList.size(); i++) {
            if (chatList.get(i).getMessageId() == newMsg.getMessageId()) {
                chatList.set(i, newMsg);
                break;
            }
        }

        submitChatList(false);
    }


    private void safeScrollToBottom() {
        if (chatAdapter != null && chatAdapter.getItemCount() > 0) {
            chatRecyclerView.post(() ->
                    chatRecyclerView.smoothScrollToPosition(chatAdapter.getItemCount() - 1)
            );
        }
    }

    private void scrollToBottomSmooth() {
        if (chatAdapter.getItemCount() > 0) {
            chatRecyclerView.post(() -> {
                safeScrollToBottom();
            } );
        }
    }

    private void submitChatList(boolean scrollToBottom) {
        chatAdapter.submitList(new ArrayList<>(chatList), () -> {
            if (scrollToBottom) {
                scrollToBottomSmooth();
            }
        });
    }

    private boolean isMessageAlreadyExists(int id) {
        for (ChatMessage msg : chatList) {
            if (msg.getMessageId() == id) {
                Log.d("SOCKET_DEBUG", "Duplicate message skipped: " + id);
                return true;
            }
        }
        return false;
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

        runOnUiThread(() -> {
            try {
                int partnerId = data.getInt("partner_id");

                if (partnerId == currentChatUserId) {

                    updateMessagesStatus("sent", "delivered");

                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onMessagesRead(JSONObject data) {

        runOnUiThread(() -> {
            try {
                int partnerId = data.getInt("partner_id");

                if (partnerId == currentChatUserId) {

                    updateMessagesStatus("delivered", "read");

                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onConversationRead(JSONObject data) {

        runOnUiThread(() -> {
            try {

                String partnerId = data.optString("partner_id");

                if (partnerId == null || partnerId.isEmpty()) return;


                UnreadManager.clearUnread(partnerId);

                updateMessagesStatus(null, "read");

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onIncomingCall(JSONObject data) {
        runOnUiThread(() -> {
            try {
                int callerId = data.getInt("caller_id");
                String callerName = data.optString("caller_name", "Incoming Call");

                if (callerId == currentChatUserId) {

                    ChatMessage message = new ChatMessage(
                            false,
                            callerName,
                            null,
                            null,
                            null,
                            getCurrentTime(),
                            MessageType.INCOMING_CALL,
                            null,
                            (int) (System.currentTimeMillis() % Integer.MAX_VALUE),
                            "delivered"
                    );

                    addMessageWithDate(message);
                    submitChatList(true);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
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


    private void updateMessagesStatus(String fromStatus, String toStatus) {

        boolean updated = false;

        for (ChatMessage msg : chatList) {

            if (msg.isSender()) {

                if (fromStatus == null || fromStatus.equals(msg.getStatus())) {

                    msg.setStatus(toStatus);
                    updated = true;
                }
            }
        }

        if (updated) {
            submitChatList(false);
        }
    }

    @Override
    public void onUnreadCountsSync(JSONObject data) {

        runOnUiThread(() -> {
            try {

                JSONObject convoUnread = data.optJSONObject("conversation_unread");

                if (convoUnread == null) return;

                Map<String, Integer> unreadMap = new HashMap<>();

                Iterator<String> keys = convoUnread.keys();

                while (keys.hasNext()) {
                    String key = keys.next();
                    unreadMap.put(key, convoUnread.optInt(key, 0));
                }

                UnreadManager.setUnreadMap(unreadMap);

                Log.d("UNREAD_SYNC", "Updated unread map: " + unreadMap);

            } catch (Exception e) {
                e.printStackTrace();
            }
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

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void openVideoPicker() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("video/*");
        videoLauncher.launch(intent);
    }

    private void openCameraSafe() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    101
            );
        } else {
            openCamera();
        }
    }

    private void startTimer() {

        timerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {

                seconds++;

                timerView.setText(formatDuration(seconds));

                timerHandler.postDelayed(this, 1000);
            }
        }, 1000);
    }

    private String formatDuration(int sec) {

        int min = sec / 60;
        int seconds = sec % 60;

        return String.format(Locale.getDefault(),
                "%02d:%02d",
                min,
                seconds);
    }


    private void sendVoiceMessage() {

        Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setContentView(R.layout.dialog_voice_recorder);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        ImageView micAnimation = dialog.findViewById(R.id.micAnim);
        timerView = dialog.findViewById(R.id.tvTimer);
        View btnStop = dialog.findViewById(R.id.btnStop);
        View btnSend = dialog.findViewById(R.id.btnSend);

        voiceRecorder = new VoiceRecorder();

        String path = voiceRecorder.start(this);

        isRecording = true;
        seconds = 0;

        startTimer();


        btnStop.setOnClickListener(v -> {

            if (isRecording) {

                voiceRecorder.stop();
                isRecording = false;

                timerHandler.removeCallbacksAndMessages(null);

                btnStop.setAlpha(0.5f);

                Toast.makeText(this, "Recording stopped", Toast.LENGTH_SHORT).show();
            }

        });

        View btnCancel = dialog.findViewById(R.id.btnCancel);

        btnCancel.setOnClickListener(v -> {

            if (isRecording) {
                voiceRecorder.stop();
                timerHandler.removeCallbacksAndMessages(null);
            }

            dialog.dismiss();
        });

        btnSend.setOnClickListener(v -> {

            if (isRecording) {
                voiceRecorder.stop();
                timerHandler.removeCallbacksAndMessages(null);
            }

            dialog.dismiss();

            Uri audioUri = Uri.fromFile(new File(path));

            sendChatMessage(
                    MessageType.AUDIO,
                    null,
                    audioUri,
                    formatDuration(seconds)
            );

        });

        dialog.show();
    }

    private void openCamera() {

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "chat_camera_image");

        cameraImageUri = getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

        intent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
        cameraLauncher.launch(intent);
    }


    private void addMessageWithDate(ChatMessage message) {

        String currentDate = formatDate(message.getTime());

        String lastDate = null;

        for (int i = chatList.size() - 1; i >= 0; i--) {

            ChatMessage m = chatList.get(i);

            if (m.getType() == MessageType.DATE) {
                lastDate = m.getText();
                break;
            }
        }

        if (lastDate == null || !lastDate.equals(currentDate)) {

            chatList.add(new ChatMessage(
                    false,
                    currentDate,
                    null,
                    null,
                    null,
                    message.getTime(),
                    MessageType.DATE,
                    null,
                    (int) (System.currentTimeMillis() % Integer.MAX_VALUE),
                    null
            ));
        }

        chatList.add(message);
    }


    private void openIncomingCallScreen(ChatMessage message) {

        if (!isValidReceiver()) {
            Toast.makeText(this, "User not available", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, IncomingCallActivity.class);

        intent.putExtra("USER_ID", receiverId);
        intent.putExtra("CALLER_NAME", message.getText());
        intent.putExtra("CALL_TYPE", "chat");

        startActivity(intent);
    }

    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    public String formatDate(String time) {

        try {

            SimpleDateFormat input =
                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

            Date messageDate = input.parse(time);

            Calendar msgCal = Calendar.getInstance();
            msgCal.setTime(messageDate);

            Calendar today = Calendar.getInstance();

            if (today.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR) &&
                    today.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)) {
                return "Today";
            }

            today.add(Calendar.DAY_OF_YEAR, -1);

            if (today.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR) &&
                    today.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)) {
                return "Yesterday";
            }

            SimpleDateFormat out =
                    new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

            return out.format(messageDate);

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
