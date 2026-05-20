package com.genz.genztalks.activities.call;

import android.annotation.SuppressLint;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.genz.genztalks.R;
import com.genz.genztalks.helper.AppLifecycleTracker;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.firebase.CallRingtoneService;
import com.genz.genztalks.utils.firebase.MyFirebaseMessagingService;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallManager;

import org.json.JSONObject;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class IncomingCallActivity extends BaseActivity implements SocketListener {

    int callerId;

    ImageView profileImg;
    TextView tvName;
    private MediaPlayer mediaPlayer;
    private MainViewModel viewModel;

    private String source;

    private Vibrator vibrator;

    private Handler autoRejectHandler = new Handler();
    private Runnable autoRejectRunnable;


    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_incoming_call);
        setStatusBar(Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        Log.e("CALL_DEBUG", "IncomingCallActivity opened");
        String action = getIntent().getStringExtra("action");
        callerId = getIntent().getIntExtra("CALLER_ID", -1);
        source = getIntent().getStringExtra("SOURCE");
        if (source == null || source.isEmpty()) {
            source = "gt";
        }


        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );




        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

            }
        });

        setFinishOnTouchOutside(false);

        if ("accept".equals(action)) {
            acceptCall();
            return;
        }

        if ("reject".equals(action)) {
            rejectCall();
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);

            KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
            if (km != null) {
                km.requestDismissKeyguard(this, null);
            }
        }




        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        vibrator.vibrate(VibrationEffect.createWaveform(
                new long[]{0, 1000, 1000}, 0
        ));

        profileImg = findViewById(R.id.profileimg);
        tvName = findViewById(R.id.tvName);
        String callerName = getIntent().getStringExtra("caller_name");


        if (callerName != null && !callerName.isEmpty()) {
            tvName.setText(callerName);
        } else {
            tvName.setText("Incoming Call");
        }


        if (AppLifecycleTracker.isAppInForeground()) {

            stopService(new Intent(this, CallRingtoneService.class));
            startRingtone();

        } else {



            Log.e("CALL_DEBUG", "Background → Service ringtone should play");
        }

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        getUserProfile();
        setVolumeControlStream(AudioManager.STREAM_RING);

        startRippleAnimation();
        startButtonAnimation();

        findViewById(R.id.btnAccept).setOnClickListener(v -> acceptCall());

        findViewById(R.id.btnReject).setOnClickListener(v -> rejectCall());

        autoRejectRunnable = () -> rejectCall();

        autoRejectHandler.postDelayed(autoRejectRunnable, 30000);

    }


    private BroadcastReceiver callReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            String action = intent.getStringExtra("action");

            if ("accept".equals(action)) {
                acceptCall();
            } else if ("reject".equals(action)) {
                rejectCall();
            }
        }
    };

    private void stopAllRingtone() {

        stopService(new Intent(this, CallRingtoneService.class));

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (vibrator != null) {
            vibrator.cancel();
        }
    }





    private void startRingtone() {

        try {

            AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

            if (audioManager != null) {

                audioManager.setMode(AudioManager.MODE_NORMAL);
                audioManager.setSpeakerphoneOn(true);

                int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);
            }

            mediaPlayer = MediaPlayer.create(this, R.raw.incoming_call);
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setLooping(true);
            mediaPlayer.start();

            Log.e("CALL_DEBUG","Ringtone Started");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void getUserProfile() {

        viewModel.getUserProfile(callerId).observe(this, resource -> {

            if(resource == null) return;

            if(resource.status == Resource.Status.SUCCESS) {

                profileData data = resource.data.getUserProfile();

                if (data != null) {

                    if (data.getFullName() != null) {
                        tvName.setText(data.getFullName());
                    }

                    String avatar = data.getAvatarUrl();

                    if (avatar != null && !avatar.isEmpty()) {

                        String imageUrl = ApiConstants.IMAGE_BASE_URL + avatar;

                        Glide.with(this)
                                .load(imageUrl)
                                .placeholder(R.drawable.logo)
                                .into(profileImg);
                    }

                }
            }

        });
    }

    private void startRippleAnimation() {

        Animation ripple1 = AnimationUtils.loadAnimation(this, R.anim.ripple_scale);
        Animation ripple2 = AnimationUtils.loadAnimation(this, R.anim.ripple_scale);
        Animation ripple3 = AnimationUtils.loadAnimation(this, R.anim.ripple_scale);

        ripple2.setStartOffset(600);
        ripple3.setStartOffset(1200);

        findViewById(R.id.ripple1).startAnimation(ripple1);
        findViewById(R.id.ripple2).startAnimation(ripple2);
        findViewById(R.id.ripple3).startAnimation(ripple3);
    }

    private void startButtonAnimation() {

        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.button_pulse);

        findViewById(R.id.btnAccept).startAnimation(pulse);
        findViewById(R.id.btnReject).startAnimation(pulse);
    }

    private void acceptCall() {

        stopAllRingtone();

        if (callerId <= 0) {
            Log.e("CALL_DEBUG", "Cannot accept call: invalid callerId = " + callerId);
            finish();
            return;
        }

        cancelCallNotification();
        stopService(new Intent(this, CallRingtoneService.class));

        stopAllRingtone();

        if (autoRejectHandler != null && autoRejectRunnable != null) {
            autoRejectHandler.removeCallbacks(autoRejectRunnable);
        }
        try {

            JSONObject obj = new JSONObject();
            obj.put("callerId", callerId);


            if (SocketManager.getInstance().isConnected()) {
                SocketManager.getInstance().emit("call:accept", obj);
            } else {
                Log.e("CALL_DEBUG", "Socket not connected, retry needed");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Intent intent;
        if ("chat".equals(source)) {
            intent = new Intent(this, ChatCallActivity.class);
        } else {
            intent = new Intent(this, AudioCallActivity.class);
        }
        intent.putExtra("USER_ID", callerId);
        intent.putExtra("IS_INCOMING", true);
        intent.putExtra("IS_RECEIVER", true);
        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );
        startActivity(intent);

        finish();
    }

    private void rejectCall() {

        stopAllRingtone();

        if (callerId <= 0) {
            Log.e("CALL_DEBUG", "Cannot reject call: invalid callerId = " + callerId);
            finish();
            return;
        }

        cancelCallNotification();
        stopService(new Intent(this, CallRingtoneService.class));

        if (autoRejectHandler != null && autoRejectRunnable != null) {
            autoRejectHandler.removeCallbacks(autoRejectRunnable);
        }

        stopAllRingtone();
        try {

            JSONObject obj = new JSONObject();
            obj.put("callerId", callerId);

            SocketManager.getInstance().emit("call:reject", obj);

        } catch (Exception e) {
            e.printStackTrace();
        }

        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAllRingtone();

//        CallManager.getInstance().resetIncomingScreen();
    }


    @Override
    protected void onStart() {
        super.onStart();
        SocketManager.getInstance().addListener(this);

        try {
            unregisterReceiver(callReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        SocketManager.getInstance().removeListener(this);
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

        runOnUiThread(() -> {

            Log.e("CALL_DEBUG", "Call rejected from sender");

            stopAllRingtone();

            if (autoRejectHandler != null && autoRejectRunnable != null) {
                autoRejectHandler.removeCallbacks(autoRejectRunnable);
            }

//            CallManager.getInstance().resetIncomingScreen();

            finish();
        });
    }

    @Override
    public void onCallEnded(JSONObject data) {

        try {

            boolean isValid = false;

            if (data.has("caller_id")) {
                int endedCallerId = data.optInt("caller_id");

                Log.e("CALL_DEBUG", "Incoming callerId: " + callerId);
                Log.e("CALL_DEBUG", "Ended callerId: " + endedCallerId);

                isValid = (endedCallerId == callerId);

            } else {
                Log.e("CALL_DEBUG", "No caller_id in socket → accepting event");
                isValid = true;
            }

            if (!isValid) {
                Log.e("CALL_DEBUG", "Ignoring call:end for different caller");
                return;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        runOnUiThread(() -> {

            Log.e("CALL_DEBUG", "Call ended by caller");

            stopAllRingtone();

            if (autoRejectHandler != null && autoRejectRunnable != null) {
                autoRejectHandler.removeCallbacks(autoRejectRunnable);
            }

            finish();
        });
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

    }

    private void cancelCallNotification() {
        NotificationManagerCompat.from(this).cancel(MyFirebaseMessagingService.CALL_NOTIFICATION_ID);
    }
}