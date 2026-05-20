package com.genz.genztalks.activities.home;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.genz.genztalks.R;
import com.genz.genztalks.fragments.AddPostFragment;
import com.genz.genztalks.fragments.ChatFragment;
import com.genz.genztalks.fragments.GtFragment;
import com.genz.genztalks.fragments.HomeFragment;
import com.genz.genztalks.fragments.ProfileFragment;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.helper.UnreadState;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONObject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HomeActivity2 extends BaseActivity implements SocketListener {

    public BottomNavigationView bottomNav;
    private static final int AUDIO_PERMISSION_CODE = 101;
    private static final int NOTIFICATION_PERMISSION_CODE = 102;

    private MaterialCardView bottomCard;

    private boolean isKeyboardVisible = false;
    private MainViewModel viewModel;
    private String token = null;

    private final HomeFragment homeFragment = new HomeFragment();
    private final ChatFragment chatFragment = new ChatFragment();
    private final GtFragment gtFragment = new GtFragment();
    private final AddPostFragment addPostFragment = new AddPostFragment();
    private final ProfileFragment profileFragment = new ProfileFragment();

    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home2);
        setStatusBar(Color.BLACK);
        bottomCard = findViewById(R.id.bottomCard);
        bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setItemIconTintList(null);

        SocketManager.getInstance().addListener(this);

        View root = findViewById(R.id.bottomCard);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {

            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;

            v.setPadding(
                    v.getPaddingLeft(),
                    v.getPaddingTop(),
                    v.getPaddingRight(),
                    bottomInset
            );

            return insets;
        });

        setupKeyboardListener();
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        getProfile();

        if (savedInstanceState == null) {

            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.container, homeFragment)
                    .commit();

            activeFragment = homeFragment;
        }

        boolean openProfile = getIntent().getBooleanExtra("open_profile", false);
        boolean openGt = getIntent().getBooleanExtra("open_gt", false);

        if (openProfile) {

            openProfileFragment();

        } else if (openGt) {

            openGtFragment();

        } else {

//            loadFragment(new HomeFragment(), false);

//            loadFragment(homeFragment);

        }

        requestAudioPermission();
        checkNotificationPermissionAndFetchToken();

        // Default fragment
        //        loadFragment(new HomeFragment(), false);

//        bottomNav.setOnItemSelectedListener(item -> {
//
//            if (item.getItemId() == R.id.nav_home) {
//
//                Fragment current = getSupportFragmentManager()
//                        .findFragmentById(R.id.container);
//
//                if (!(current instanceof HomeFragment)) {
//
//                    clearBackStack();
//                    loadFragment(new HomeFragment(), false);
//
//                }
//            } else if (item.getItemId() == R.id.nav_chat) {
//                loadFragment(new ChatFragment(), true);
//            } else if (item.getItemId() == R.id.nav_gt) {
//                loadFragment(new GtFragment(), true);
//            } else if (item.getItemId() == R.id.nav_add) {
//                loadFragment(new AddPostFragment(), true);
//            } else if (item.getItemId() == R.id.nav_profile) {
//                loadFragment(new ProfileFragment(), true);
//            }
//
//            return true;
//        });


        bottomNav.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_home) {

                loadFragment(homeFragment);

            } else if (item.getItemId() == R.id.nav_chat) {

                loadFragment(chatFragment);

            } else if (item.getItemId() == R.id.nav_gt) {

                loadFragment(gtFragment);

            } else if (item.getItemId() == R.id.nav_add) {

                loadFragment(addPostFragment);

            } else if (item.getItemId() == R.id.nav_profile) {

                loadFragment(profileFragment);
            }

            return true;
        });


        getSupportFragmentManager().addOnBackStackChangedListener(() -> {
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.container);

            if (current instanceof HomeFragment) {
                bottomNav.getMenu().findItem(R.id.nav_home).setChecked(true);
            } else if (current instanceof ChatFragment) {
                bottomNav.getMenu().findItem(R.id.nav_chat).setChecked(true);
            } else if (current instanceof GtFragment) {
                bottomNav.getMenu().findItem(R.id.nav_gt).setChecked(true);
            } else if (current instanceof AddPostFragment) {
                bottomNav.getMenu().findItem(R.id.nav_add).setChecked(true);
            } else if (current instanceof ProfileFragment) {
                bottomNav.getMenu().findItem(R.id.nav_profile).setChecked(true);
            }
        });

//        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//
//                if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
//                    getSupportFragmentManager().popBackStack();
//                } else {
//                    finish();
//                }
//            }
//        });


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{
                                Manifest.permission.BLUETOOTH_CONNECT
                        },
                        1001
                );
            }
        }


        createChannels();

//        observeUnreadCounts();

    }

    @Override
    protected void onResume() {
        super.onResume();
        observeUnreadCounts();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        SocketManager.getInstance().removeListener(this);
    }


    private void setupKeyboardListener() {

        View root = findViewById(android.R.id.content);

        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {

            Rect r = new Rect();
            root.getWindowVisibleDisplayFrame(r);

            int screenHeight = root.getRootView().getHeight();
            int keypadHeight = screenHeight - r.bottom;

            boolean isOpen = keypadHeight > screenHeight * 0.15;

            if (isOpen == isKeyboardVisible) return; // no duplicate calls

            isKeyboardVisible = isOpen;

            if (isKeyboardVisible) {
                hideBottomBar();
            } else {
                showBottomBar();
            }
        });
    }


    private void hideBottomBar() {
        bottomCard.animate()
                .translationY(bottomCard.getHeight())
                .setDuration(200)
                .start();
    }

    private void showBottomBar() {
        bottomCard.animate()
                .translationY(0)
                .setDuration(200)
                .start();
    }


    public void openGtFragment() {

        bottomNav.setSelectedItemId(R.id.nav_gt);

        clearBackStack();

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, new GtFragment())
                .addToBackStack(null)
                .commit();
    }

    private void observeUnreadCounts() {

        viewModel.getUnreadCounts().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    Log.d("UNREAD_DEBUG", "Loading unread counts...");
                    break;

                case SUCCESS:

                    int unreadCount = 0;

                    if (resource.data != null) {

                        unreadCount = resource.data.getUnreadChatMessages();

                        Log.d("UNREAD_DEBUG", "Unread count: " + unreadCount);

                    } else {
                        Log.e("UNREAD_DEBUG", "Response NULL");
                    }

//                    showChatBadge(unreadCount);

                    break;

                case ERROR:

                    Log.e("UNREAD_DEBUG", "Error: " + resource.message);
                    break;
            }
        });
    }


    public void showChatBadge(int count) {

        BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_chat);

        if (count > 0) {

            badge.setVisible(true);
            badge.setNumber(count);


            badge.setBackgroundColor(getResources().getColor(R.color.error));
            badge.setBadgeTextColor(getResources().getColor(android.R.color.white));

        } else {

            badge.setVisible(false);
        }
    }


    private void requestAudioPermission() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.RECORD_AUDIO,
                            Manifest.permission.MODIFY_AUDIO_SETTINGS
                    },
                    AUDIO_PERMISSION_CODE
            );

        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == AUDIO_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show();

                checkNotificationPermissionAndFetchToken();

            } else {
                Toast.makeText(this, "Microphone permission required", Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == NOTIFICATION_PERMISSION_CODE) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                fetchFcmToken();

            } else {
                Toast.makeText(this, "Notification permission required", Toast.LENGTH_SHORT).show();
            }
        }
    }


    private void checkNotificationPermissionAndFetchToken() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE
                );
            } else {
                fetchFcmToken();
            }
        } else {
            fetchFcmToken();
        }
    }



    private void fetchFcmToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {

                String fcmToken = task.getResult();

                Log.d("FCM_TOKEN", "Token: " + fcmToken);


                String savedToken = SharedPref.getInstance(this).getFcmToken();

                if (savedToken == null || !savedToken.equals(fcmToken)) {

                    SharedPref.getInstance(this).saveFcmToken(fcmToken);

                    sendFcmTokenToServer(fcmToken);
                }

            } else {
                Log.e("FCM_TOKEN", "Error fetching FCM token", task.getException());
            }
        });
    }

    private void sendFcmTokenToServer(String token) {

        viewModel.fcmToken(token).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    Log.d("FCM_API", "Sending token...");
                    break;

                case SUCCESS:
                    Log.d("FCM_API", "Token sent successfully");
                    break;

                case ERROR:
                    Log.e("FCM_API", "Error: " + resource.message);
                    break;
            }
        });
    }


    //    private void loadFragment(Fragment fragment, boolean addToBackStack) {
    //
    //        if (addToBackStack) {
    //            getSupportFragmentManager()
    //                    .beginTransaction()
    //                    .replace(R.id.container, fragment)
    //                    .addToBackStack(null)
    //                    .commit();
    //        } else {
    //            getSupportFragmentManager()
    //                    .beginTransaction()
    //                    .replace(R.id.container, fragment)
    //                    .commit();
    //        }
    //    }


    private void setBottomProfileIcon(String url) {

        if (url == null || url.isEmpty()) return;

        if (!url.startsWith("http")) {
            url = ApiConstants.IMAGE_BASE_URL + url;
        }

        Glide.with(this)
                .asBitmap()
                .load(url)
                .circleCrop()
                .override(80, 80)
                .into(new CustomTarget<Bitmap>() {

                    @Override
                    public void onResourceReady(@NonNull Bitmap bitmap,
                                                @Nullable Transition<? super Bitmap> transition) {

                        BitmapDrawable drawable =
                                new BitmapDrawable(getResources(), bitmap);

                        drawable.setBounds(0, 0, 80, 80);


                        bottomNav.setItemIconTintList(null);

                        bottomNav.getMenu()
                                .findItem(R.id.nav_profile)
                                .setIcon(drawable);

                        bottomNav.invalidate();
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                    }
                });
    }

    private void getProfile() {

        userLoginData user = SharedPref.getInstance(this).getUser();

        if (user == null) {
            Log.e("PROFILE_DEBUG", "User is NULL in SharedPref");
            return;
        }

        int userId = user.getId();

        Log.d("PROFILE_DEBUG", "Calling profile API with userId: " + userId);

        viewModel.getProfile(userId).observe(this, profileResponseResource -> {

            if (profileResponseResource == null) {
                Log.e("PROFILE_DEBUG", "Profile response is NULL");
                return;
            }

            Log.d("PROFILE_DEBUG", "Status: " + profileResponseResource.status);

            switch (profileResponseResource.status) {

                case SUCCESS:

                    ProfileResponse response = profileResponseResource.data;

                    Log.d("PROFILE_DEBUG", "Profile API SUCCESS");

                    if (response != null && response.getUserProfile() != null) {

                        profileData data = response.getUserProfile();

                        String avatar = data.getAvatarUrl();

                        Log.d("PROFILE_DEBUG", "Avatar URL from API: " + avatar);

                        setBottomProfileIcon(avatar);

                    } else {

                        Log.e("PROFILE_DEBUG", "UserProfile is NULL in response");

                    }

                    break;

                case ERROR:

                    Log.e("PROFILE_DEBUG", "API ERROR: " + profileResponseResource.message);

                    Toast.makeText(this,
                            profileResponseResource.message,
                            Toast.LENGTH_SHORT).show();

                    break;
            }
        });
    }


    private void loadFragment(Fragment fragment) {

        if (activeFragment == fragment) return;

        if (!fragment.isAdded()) {

            if (activeFragment == null) {

                getSupportFragmentManager()
                        .beginTransaction()
                        .add(R.id.container, fragment)
                        .commitNowAllowingStateLoss();

            } else {

                getSupportFragmentManager()
                        .beginTransaction()
                        .hide(activeFragment)
                        .add(R.id.container, fragment)
                        .commitNowAllowingStateLoss();
            }

        } else {

            getSupportFragmentManager()
                    .beginTransaction()
                    .hide(activeFragment)
                    .show(fragment)
                    .commitNowAllowingStateLoss();
        }

        activeFragment = fragment;
    }

//    private void loadFragment(Fragment fragment, boolean addToBackStack) {
//
//        Fragment current =
//                getSupportFragmentManager().findFragmentById(R.id.container);
//
//        if (current != null &&
//                current.getClass().equals(fragment.getClass())) {
//            return;
//        }
//
//        if (addToBackStack) {
//            getSupportFragmentManager()
//                    .beginTransaction()
//                    .replace(R.id.container, fragment)
//                    .addToBackStack(null)
//                    .commit();
//        } else {
//            getSupportFragmentManager()
//                    .beginTransaction()
//                    .replace(R.id.container, fragment)
//                    .commit();
//        }
//    }

    private void clearBackStack() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack(null,
                    getSupportFragmentManager().POP_BACK_STACK_INCLUSIVE);
        }
    }

    public void openProfileFragment() {

        bottomNav.setSelectedItemId(R.id.nav_profile);

        clearBackStack();

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, new ProfileFragment())
                .addToBackStack(null)
                .commit();
    }


    private void createChannels() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationManager manager = getSystemService(NotificationManager.class);

            NotificationChannel chatChannel = new NotificationChannel(
                    "chat_channel",
                    "Chat Messages",
                    NotificationManager.IMPORTANCE_HIGH
            );
            chatChannel.enableVibration(true);
            chatChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            manager.createNotificationChannel(chatChannel);


            NotificationChannel callChannel = new NotificationChannel(
                    "call_channel",
                    "Call Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            callChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            callChannel.setBypassDnd(true);
            manager.createNotificationChannel(callChannel);


            NotificationChannel silentChannel = new NotificationChannel(
                    "silent_channel",
                    "Silent Notifications",
                    NotificationManager.IMPORTANCE_LOW
            );
            silentChannel.setSound(null, null);
            manager.createNotificationChannel(silentChannel);


            NotificationChannel systemChannel = new NotificationChannel(
                    "system_channel",
                    "System",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(systemChannel);
        }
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

        if (data == null) return;

        int chatCount = data.optInt("unread_chat_messages", 0);

        Log.d("BADGE_FIX", "Chat unread count: " + chatCount);

        runOnUiThread(() -> showChatBadge(chatCount));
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
}



