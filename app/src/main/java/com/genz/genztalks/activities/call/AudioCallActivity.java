package com.genz.genztalks.activities.call;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.KeyguardManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothHeadset;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.genz.genztalks.MainActivity;
import com.genz.genztalks.R;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.firebase.CallRingtoneService;
import com.genz.genztalks.utils.firebase.MyFirebaseMessagingService;
import com.genz.genztalks.utils.socket.SocketListener;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallStateManager;
import com.genz.genztalks.utils.webtrc.WebRTCManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import org.json.JSONObject;
import org.webrtc.PeerConnection;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AudioCallActivity extends BaseActivity implements SocketListener {

    private static final int RC_RECORD_AUDIO = 9401;

    private MediaPlayer mediaPlayer;

    private boolean isCallStarted = false;

    private boolean isCallConnected = false;
    private Handler autoEndHandler = new Handler();
    private Runnable autoEndRunnable;

    private MainViewModel viewModel;

    private boolean isReceiverUser = false;


    private Handler iceHandler = new Handler();

    private boolean userSelectedAudio = false;
    private Runnable iceTimeoutRunnable;

    private boolean wasInPip = false;

    private int userId;

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothHeadset bluetoothHeadset;

    private boolean isBluetoothConnected = false;

    private FrameLayout container;


    private BroadcastReceiver screenReceiver;
    private boolean isScreenOff = false;


    private CardView profileCard;

    private boolean isInPipMode = false;

    private boolean isOfferSent = false;


    private int isFav = 0;

    public static boolean isRunning = false;

    private boolean shouldEnterPip = false;

    public static boolean isInPipGlobal = false;
    private boolean isDialogShown = false;


    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private SensorEventListener proximityListener;


    private PowerManager.WakeLock proximityWakeLock;

    private int myIsFav = 0;
    private View contentLayout;

    private ProgressBar progressBar;

    private TextView name;
    private WebRTCManager webRTCManager;

    private boolean isMicMuted = false;

    private boolean isReceiver;
    private boolean isSpeakerOn = false;

    private AudioManager audioManager;

    private ImageView image, btnMic, btnSpeaker, btnEnd, back;
    private View ripple1, ripple2, ripple3;

    private Handler callTimeoutHandler = new Handler();

    private TextView tvCalling, gt;

    private int callerId = -1;
    private long callStartTime;
    private boolean timerRunning = false;

    private MaterialCardView card;

    private Handler timerHandler = new Handler();

    private boolean webRtcSessionStarted = false;
    private boolean callEndingInProgress = false;

    private enum AudioState {
        EARPIECE,
        SPEAKER,

        BLUETOOTH
    }

    private AudioState currentAudioState = AudioState.EARPIECE;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isRunning = true;
        setContentView(R.layout.activity_audio_call);
        setStatusBar(Color.BLACK);

        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        progressBar = findViewById(R.id.Progressbar);
        contentLayout = findViewById(R.id.contentLayout);
        name = findViewById(R.id.tvName);
        btnMic = findViewById(R.id.btnMic);
        btnSpeaker = findViewById(R.id.btnSpeaker);
        btnEnd = findViewById(R.id.btnEnd);
        tvCalling = findViewById(R.id.tvCalling);
        card = findViewById(R.id.bottomControls);
        container = findViewById(R.id.rippleContainer);
        profileCard = findViewById(R.id.profileCard);
        gt = findViewById(R.id.gt);



        image = findViewById(R.id.profileimg);
        userId = getIntent().getIntExtra("USER_ID", -1);
        isReceiverUser = getIntent().getBooleanExtra("IS_RECEIVER", false);

        Log.d("CALL_DEBUG", "AudioCallActivity OPENED");

        if (userId == -1) {
            Log.e("CALL_DEBUG", "Invalid USER_ID");
            finish();
            return;
        }


        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);

        registerReceiver(screenReceiver, filter);

        CallStateManager state = CallStateManager.getInstance();
        state.isCallActive = true;
        state.isCallEnded = false;
        state.currentCallId = String.valueOf(userId);
        state.save(this);

        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
        audioManager.setSpeakerphoneOn(false);
        audioManager.setMicrophoneMute(false);
        audioManager.setBluetoothScoOn(false);
        audioManager.stopBluetoothSco();
        audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

        audioManager.setStreamVolume(
                AudioManager.STREAM_VOICE_CALL,
                audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL),
                0
        );


        registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {

                int state = intent.getIntExtra(AudioManager.EXTRA_SCO_AUDIO_STATE, -1);

                if (state == AudioManager.SCO_AUDIO_STATE_CONNECTED) {
                    Log.d("CALL_DEBUG", "SCO CONNECTED");
                }

                if (state == AudioManager.SCO_AUDIO_STATE_DISCONNECTED) {
                    Log.d("CALL_DEBUG", "SCO DISCONNECTED");
                }
            }
        }, new IntentFilter(AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED));


        currentAudioState = AudioState.EARPIECE;

        boolean isIncoming = getIntent().getBooleanExtra("IS_INCOMING", false);

        isReceiver = isIncoming;

        // Register early so we don't miss the first signaling events (offer/ice)
        // while this activity is still moving from onCreate -> onStart.
        SocketManager.getInstance().addListener(this);

        if (!isIncoming) {
            tvCalling.setText("Connecting…");
        } else {
            tvCalling.setText("Incoming…");
        }

        if (hasRecordAudioPermission()) {
            startWebRtcSession();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    RC_RECORD_AUDIO
            );
        }

        ripple1 = findViewById(R.id.ripple1);
        ripple2 = findViewById(R.id.ripple2);
        ripple3 = findViewById(R.id.ripple3);

        startRipple(ripple1, 0);
        startRipple(ripple2, 400);
        startRipple(ripple3, 800);

        if (CallStateManager.getInstance().isCallEnded) {
            finish();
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

        btnMic.setOnClickListener(v -> toggleMic());

        btnSpeaker.setOnClickListener(v -> showAudioRouteDialog());

        btnEnd.setOnClickListener(v -> endCall(true));


        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        if (sensorManager != null) {
            proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        }


        PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);

        if (powerManager != null) {
            proximityWakeLock = powerManager.newWakeLock(
                    PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK,
                    "genz:proximity_lock"
            );
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                shouldEnterPip = true;

                enterPipMode();

            }
        });


        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            shouldEnterPip = true;
            enterPipMode();
        });
        setupBluetoothDetection();
        getUserProfile();
        getMyProfile();
    }



    @Override
    protected void onResume() {
        super.onResume();

        if (isInPipMode) {
            moveTaskToBack(true);
            return;
        }

        // ==== FIX: Reset PiP flags ====
        isInPipGlobal = false;
        wasInPip = false;

        // ==== FIX: Cancel ICE timeout ====
        if (iceTimeoutRunnable != null) {
            iceHandler.removeCallbacks(iceTimeoutRunnable);
            iceTimeoutRunnable = null;
            Log.d("CALL_DEBUG", "ICE timeout cancelled in onResume");
        }

        audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
        shouldEnterPip = false;
        setupProximitySensor();

        if (sensorManager != null && proximitySensor != null && proximityListener != null) {
            sensorManager.registerListener(
                    proximityListener,
                    proximitySensor,
                    SensorManager.SENSOR_DELAY_NORMAL
            );
        }

        // ==== FIX: Trigger WebRTC reconnect if disconnected ====
        if (webRTCManager != null && !isCallConnected && !callEndingInProgress) {
            Log.d("CALL_DEBUG", "onResume - attempting WebRTC reconnect");
            // WebRTC auto-reconnects, but we can help by checking state
            if (webRTCManager.getPeerConnection() != null) {
                PeerConnection.IceConnectionState state =
                        webRTCManager.getPeerConnection().iceConnectionState();
                Log.d("CALL_DEBUG", "Current ICE state on resume: " + state);
            }
        }
    }


    @Override
    protected void onPause() {
        super.onPause();

        if (sensorManager != null && proximityListener != null) {
            sensorManager.unregisterListener(proximityListener);
        }
        releaseProximity();

        // ==== FIX: Cancel timeout when going to background ====
//        if (iceTimeoutRunnable != null) {
//            iceHandler.removeCallbacks(iceTimeoutRunnable);
//            Log.d("CALL_DEBUG", "ICE timeout cancelled in onPause");
//        }

        if (shouldEnterPip && iceTimeoutRunnable != null) {
            iceHandler.removeCallbacks(iceTimeoutRunnable);
            Log.d("CALL_DEBUG", "ICE timeout cancelled in onPause (PiP)");
        }

    }


    private void showAudioRouteDialog() {

        String[] options;

        if (isBluetoothConnected) {
            options = new String[]{"Earpiece", "Speaker", "Bluetooth"};
        } else {
            options = new String[]{"Earpiece", "Speaker"};
        }

        userSelectedAudio = true;

        new AlertDialog.Builder(this)
                .setTitle("Select Audio Output")
                .setItems(options, (dialog, which) -> {

                    if (isBluetoothConnected) {

                        switch (which) {
                            case 0:
                                setAudioState(AudioState.EARPIECE);
                                break;
                            case 1:
                                setAudioState(AudioState.SPEAKER);
                                break;
                            case 2:
                                setAudioState(AudioState.BLUETOOTH);
                                break;
                        }

                    } else {

                        if (which == 0) setAudioState(AudioState.EARPIECE);
                        else setAudioState(AudioState.SPEAKER);
                    }
                })
                .show();
    }


    private boolean hasBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void setupBluetoothDetection() {

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (bluetoothAdapter == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!hasBluetoothPermission()) {
                Log.e("CALL_DEBUG", "Bluetooth permission not granted");
                return;
            }
        }

        bluetoothAdapter.getProfileProxy(
                this,
                new BluetoothProfile.ServiceListener() {

                    @Override
                    public void onServiceConnected(int profile, BluetoothProfile proxy) {

                        if (profile == BluetoothProfile.HEADSET) {

                            bluetoothHeadset = (BluetoothHeadset) proxy;

                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                        !hasBluetoothPermission()) return;

                                if (!bluetoothHeadset.getConnectedDevices().isEmpty()) {

                                    isBluetoothConnected = true;

                                    Log.d("CALL_DEBUG", "Bluetooth connected AUTO");

                                    if (!userSelectedAudio) {
                                        setAudioState(AudioState.BLUETOOTH);
                                    }
                                }

                            } catch (SecurityException e) {
                                Log.e("CALL_DEBUG", "Bluetooth error", e);
                            }
                        }
                    }

                    @Override
                    public void onServiceDisconnected(int profile) {

                        if (profile == BluetoothProfile.HEADSET) {

                            isBluetoothConnected = false;

                            if (currentAudioState == AudioState.BLUETOOTH) {
                                setAudioState(AudioState.SPEAKER);
                            }
                        }
                    }
                },
                BluetoothProfile.HEADSET
        );
    }   

//    private void startOutgoingRingtone() {
//        try {
//            AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
//
//            if (audioManager != null) {
//                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
//                audioManager.setSpeakerphoneOn(true);
//
//                int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
//                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);
//            }
//
//            mediaPlayer = MediaPlayer.create(this, R.raw.outgoing_call);
//            mediaPlayer.setLooping(true);
//            mediaPlayer.start();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }


    private void startOutgoingRingtone()    {

        try {

            AudioManager audioManager =
                    (AudioManager) getSystemService(AUDIO_SERVICE);

            if (audioManager != null) {

                // Call mode
                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

                // Disable speaker
                audioManager.setSpeakerphoneOn(false);

                // Disable bluetooth
                audioManager.stopBluetoothSco();
                audioManager.setBluetoothScoOn(false);

                // Route to earpiece
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                    for (AudioDeviceInfo device :
                            audioManager.getAvailableCommunicationDevices()) {

                        if (device.getType()
                                == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) {

                            audioManager.setCommunicationDevice(device);
                            break;
                        }
                    }
                }

                // Set voice call volume
                int maxVolume = audioManager.getStreamMaxVolume(
                        AudioManager.STREAM_VOICE_CALL
                );

                audioManager.setStreamVolume(
                        AudioManager.STREAM_VOICE_CALL,
                        maxVolume,
                        0
                );
            }

            mediaPlayer = new MediaPlayer();

            AssetFileDescriptor afd =
                    getResources().openRawResourceFd(R.raw.outgoing_call);

            mediaPlayer.setDataSource(
                    afd.getFileDescriptor(),
                    afd.getStartOffset(),
                    afd.getLength()
            );

            afd.close();

            // IMPORTANT
            mediaPlayer.setAudioStreamType(
                    AudioManager.STREAM_VOICE_CALL
            );

            mediaPlayer.setLooping(true);

            mediaPlayer.prepare();
            mediaPlayer.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopOutgoingRingtone() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        audioManager.setSpeakerphoneOn(false);
    }


    private void setupProximitySensor() {

        if (proximitySensor == null) return;

        proximityListener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {

                float distance = event.values[0];

                boolean isNear = distance < proximitySensor.getMaximumRange();


                if (currentAudioState == AudioState.SPEAKER || currentAudioState == AudioState.BLUETOOTH) {
                    releaseProximity();
                    return;
                }

                if (isNear) {
                    acquireProximity();
                } else {
                    releaseProximity();
                }
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {
            }
        };
    }


    private void acquireProximity() {
        try {
            if (proximityWakeLock != null && !proximityWakeLock.isHeld()) {
                proximityWakeLock.acquire(10 * 60 * 1000L);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void releaseProximity() {
        try {
            if (proximityWakeLock != null && proximityWakeLock.isHeld()) {
                proximityWakeLock.release();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void enterPipMode() {

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {

            android.util.Rational aspectRatio = new android.util.Rational(1, 1);

            android.app.PictureInPictureParams params =
                    new android.app.PictureInPictureParams.Builder()
                            .setAspectRatio(aspectRatio)
                            .build();

            enterPictureInPictureMode(params);
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();

        if (!callEndingInProgress && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            enterPipMode();
        }
    }

    @Override
    public void onPictureInPictureModeChanged(boolean isInPipMode, Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPipMode, newConfig);


        this.isInPipMode = isInPipMode;
        isInPipGlobal = isInPipMode;

//        if (!isInPipMode && wasInPip) {
//
//            Log.d("CALL_DEBUG", "User exited PiP");
//
//            if (!callEndingInProgress) {
//                endCall();
//            }
//
//            wasInPip = false;
//        }


        if (isInPipMode) {
            wasInPip = true;

            container.setVisibility(View.GONE);
            profileCard.setVisibility(View.GONE);
            card.setVisibility(View.GONE);
            btnMic.setVisibility(View.GONE);
            btnSpeaker.setVisibility(View.GONE);
            btnEnd.setVisibility(View.GONE);
            ripple1.setVisibility(View.GONE);
            ripple2.setVisibility(View.GONE);
            ripple3.setVisibility(View.GONE);

        } else {
            container.setVisibility(View.VISIBLE);
            profileCard.setVisibility(View.VISIBLE);
            btnMic.setVisibility(View.VISIBLE);
            btnSpeaker.setVisibility(View.VISIBLE);
            btnEnd.setVisibility(View.VISIBLE);
            ripple1.setVisibility(View.VISIBLE);
            ripple2.setVisibility(View.VISIBLE);
            ripple3.setVisibility(View.VISIBLE);
            card.setVisibility(View.VISIBLE);

//            if (!isFinishing() && !callEndingInProgress) {
//                endCall();
//            }
        }
    }


    private void getUserProfile() {

        viewModel.getUserProfile(userId).removeObservers(this);

        viewModel.getUserProfile(userId).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    contentLayout.setVisibility(View.GONE);
                    break;

                case SUCCESS:

                    ProfileResponse response = resource.data;

                    if (response == null || response.getUserProfile() == null) {
                        return;
                    }

                    progressBar.setVisibility(View.GONE);
                    contentLayout.setVisibility(View.VISIBLE);

                    profileData data = response.getUserProfile();
                    name.setText(data.getFullName());

                    String avatar = data.getAvatarUrl();

                    isFav = data.getIsFav();

                    if (avatar != null && !avatar.isEmpty()) {
                        String imageUrl = ApiConstants.IMAGE_BASE_URL + avatar;

                        Glide.with(this)
                                .load(imageUrl)
                                .placeholder(R.drawable.logo)
                                .error(R.drawable.logo)
                                .into(image);
                    } else {
                        image.setImageResource(R.drawable.logo);
                    }

                    break;

                case ERROR:
                    // Stay loading, show nothing
                    progressBar.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                    contentLayout.setVisibility(View.GONE);
                    break;
            }
        });
    }


    @Override
    public void onCreatorAvailable(JSONObject data) {

        runOnUiThread(() -> {

            try {

                String creatorName = data.getString("creatorName");

                Toast.makeText(
                        this,
                        creatorName + " is now available! Tap to call.",
                        Toast.LENGTH_LONG
                ).show();

            } catch (Exception e) {
                e.printStackTrace();
            }

        });

    }

    private void startCallTimer() {

        if (timerRunning) return;

        callStartTime = System.currentTimeMillis();
        timerRunning = true;

        timerHandler.post(new Runnable() {
            @Override
            public void run() {

                if (!timerRunning) return;

                long elapsed = System.currentTimeMillis() - callStartTime;

                int seconds = (int) (elapsed / 1000) % 60;
                int minutes = (int) ((elapsed / (1000 * 60)) % 60);
                int hours = (int) ((elapsed / (1000 * 60 * 60)));

                String time;

                if (hours > 0) {
                    time = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                } else {
                    time = String.format("%02d:%02d", minutes, seconds);
                }

                tvCalling.setText(time);

                timerHandler.postDelayed(this, 1000);
            }
        });
    }


    private void stopCallTimer() {
        timerRunning = false;
        timerHandler.removeCallbacksAndMessages(null);
    }

    private void toggleMic() {

        if (webRTCManager == null) return;

        isMicMuted = !isMicMuted;

        webRTCManager.setMicEnabled(!isMicMuted);

        if (isMicMuted) {
            btnMic.setImageResource(R.drawable.microphone);
            Toast.makeText(this, "Mic muted", Toast.LENGTH_SHORT).show();
        } else {
            btnMic.setImageResource(R.drawable.mic);
            Toast.makeText(this, "Mic unmuted", Toast.LENGTH_SHORT).show();
        }
    }




    private void forceEarpiece() {

        try {

            audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

            // remove speaker
            audioManager.setSpeakerphoneOn(false);

            // remove bluetooth
            audioManager.stopBluetoothSco();
            audioManager.setBluetoothScoOn(false);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                // clear previous communication route
                audioManager.clearCommunicationDevice();

                // small wait for route release
                new Handler(getMainLooper()).postDelayed(() -> {

                    for (AudioDeviceInfo device :
                            audioManager.getAvailableCommunicationDevices()) {

                        Log.d("AUDIO_ROUTE",
                                "AVAILABLE DEVICE = " + device.getType());

                        if (device.getType()
                                == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE) {

                            boolean result =
                                    audioManager.setCommunicationDevice(device);

                            Log.d("AUDIO_ROUTE",
                                    "EARPIECE RESULT = " + result);

                            break;
                        }
                    }

                    Log.d("AUDIO_ROUTE",
                            "FINAL => MODE="
                                    + audioManager.getMode()
                                    + " SCO="
                                    + audioManager.isBluetoothScoOn()
                                    + " SPEAKER="
                                    + audioManager.isSpeakerphoneOn());

                }, 300);

            } else {

                // old android fallback
                audioManager.setSpeakerphoneOn(false);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void setAudioState(AudioState state) {

        currentAudioState = state;

        audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

        switch (state) {

            case EARPIECE:
                Log.d("AUDIO_ROUTE",
                        "Mode=" + audioManager.getMode() +
                                " SCO=" + audioManager.isBluetoothScoOn() +
                                " Speaker=" + audioManager.isSpeakerphoneOn()
                );
                forceEarpiece();
                btnSpeaker.setImageResource(R.drawable.volume_dim);
                break;

            case SPEAKER:
                audioManager.stopBluetoothSco();
                audioManager.setBluetoothScoOn(false);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    audioManager.clearCommunicationDevice();
                }

                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                audioManager.setSpeakerphoneOn(true);

                currentAudioState = AudioState.SPEAKER;
                btnSpeaker.setImageResource(R.drawable.volume);
                break;

            case BLUETOOTH:

                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

                audioManager.setSpeakerphoneOn(false);

                audioManager.startBluetoothSco();
                audioManager.setBluetoothScoOn(true);

                new Handler().postDelayed(() -> {

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                        for (AudioDeviceInfo device :
                                audioManager.getAvailableCommunicationDevices()) {

                            if (device.getType()
                                    == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {

                                boolean ok =
                                        audioManager.setCommunicationDevice(device);

                                Log.d("AUDIO_ROUTE",
                                        "BT ROUTED = " + ok);

                                break;
                            }
                        }
                    }

                }, 500);

                btnSpeaker.setImageResource(R.drawable.bluetooth);

                break;
        }
    }


    private void handleCallEndUI() {

        if (isDialogShown) return;

        isDialogShown = true;

        Log.d("CALL_DEBUG", "END → timerRunning: " + timerRunning +
                " callStartTime: " + callStartTime +
                " isCallConnected: " + isCallConnected);

        Log.d("CALL_DEBUG", "handleCallEndUI → connected: " + isCallConnected + ", timer: " + timerRunning);

        if (timerRunning || callStartTime > 0) {

            runOnUiThread(() -> {
                if (isReceiverUser) {
                    showNoteDialog();
                } else {
                    showFeedbackDialog();
                }
            });

        } else {
            finish();
        }
    }


    private void endCall(boolean userInitiated) {

        if (callEndingInProgress) return;

        callEndingInProgress = true;

        stopCallTimer();
        stopOutgoingRingtone();

        if (userInitiated) {

            Log.d("CALL_DEBUG", "User initiated end");

            try {

                JSONObject obj = new JSONObject();
                obj.put("otherUserId", userId);

                SocketManager.getInstance().emit("call:end", obj);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (webRTCManager != null) {
            webRTCManager.close();
            webRTCManager = null;
        }

        handleCallEndUI();
    }


//    private void endCall() {
//        if (callEndingInProgress) return;
//        callEndingInProgress = true;
//
//        stopCallTimer();
//        stopOutgoingRingtone();
//        autoEndHandler.removeCallbacks(autoEndRunnable);
//
//        CallStateManager state = CallStateManager.getInstance();
//        state.isCallActive = false;
//        state.isCallEnded = true;
//        state.currentCallId = "";
//        state.save(this);
//
//        NotificationManagerCompat.from(this)
//                .cancel(MyFirebaseMessagingService.CALL_NOTIFICATION_ID);
//
//        stopService(new Intent(this, CallRingtoneService.class));
//
//        boolean userInitiated = isFinishing() || !isDestroyed();
//
//        if (userInitiated) {
//            Log.d("CALL_DEBUG", "User initiated call end");
//
//            try {
//                long duration = isCallConnected
//                        ? (System.currentTimeMillis() - callStartTime) / 1000
//                        : 0;
//
//                JSONObject obj = new JSONObject();
//                obj.put("otherUserId", userId);
//                obj.put("duration", duration);
//
//                SocketManager.getInstance().emit("call:end", obj);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//
//            if (webRTCManager != null) {
//                webRTCManager.close();
//                webRTCManager = null;
//            }
//
//            audioManager.setMode(AudioManager.MODE_NORMAL);
//            audioManager.setSpeakerphoneOn(false);
//            audioManager.setMicrophoneMute(false);
//            audioManager.stopBluetoothSco();
//            audioManager.setBluetoothScoOn(false);
//
//            handleCallEndUI();  // ← Sirf yahan!
//
//        } else {
//            Log.d("CALL_DEBUG", "System destroy - NOT ending UI, preserving for reconnect");
//
//
//            // But DO cleanup audio manager partially to avoid conflicts
//            audioManager.setMicrophoneMute(false);
//            audioManager.stopBluetoothSco();
//            audioManager.setBluetoothScoOn(false);
//
//        }
//    }

    private void handleCallEnd(String source) {
        Log.e("CALL_DEBUG", "Call ended from: " + source);

        stopCallTimer();
        stopOutgoingRingtone();

        if (webRTCManager != null) {
            webRTCManager.close();
        }

        audioManager.setMode(AudioManager.MODE_NORMAL);
        audioManager.setSpeakerphoneOn(false);
        audioManager.setMicrophoneMute(false);

        if (isCallConnected) {
            if (myIsFav == 1) {
                showNoteDialog();
            } else {
                showFeedbackDialog();
            }
        } else {
            finish();
        }
    }

    private void startRipple(View view, long delay) {

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.8f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.8f);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0.5f, 0f);

        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);
        alpha.setRepeatCount(ValueAnimator.INFINITE);

        scaleX.setRepeatMode(ValueAnimator.RESTART);
        scaleY.setRepeatMode(ValueAnimator.RESTART);
        alpha.setRepeatMode(ValueAnimator.RESTART);

        scaleX.setDuration(1000);
        scaleY.setDuration(1000);
        alpha.setDuration(1000);

        scaleX.setStartDelay(delay);
        scaleY.setStartDelay(delay);
        alpha.setStartDelay(delay);

        scaleX.setInterpolator(new LinearInterpolator());
        scaleY.setInterpolator(new LinearInterpolator());
        alpha.setInterpolator(new LinearInterpolator());

        scaleX.start();
        scaleY.start();
        alpha.start();
    }

    @Override
    public void onConnected() {
        runOnUiThread(() -> {
            if (!isReceiver && tvCalling != null && !timerRunning) {
                tvCalling.setText("Ringing…");
            }
        });
    }

    @Override
    public void onDisconnected() {
        runOnUiThread(() -> {
            if (!isReceiver && tvCalling != null && !timerRunning) {
                tvCalling.setText("Reconnecting…");
            }
        });
    }

    @Override
    public void onConnectError(String error) {
        runOnUiThread(() -> {
            if (!isReceiver && tvCalling != null && !timerRunning) {
                tvCalling.setText("Network error — retrying…");
            }
        });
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
        runOnUiThread(() -> {

            if (webRTCManager == null) return;


            if (isOfferSent) return;
            isOfferSent = true;
            tvCalling.setText("Connecting…");

            webRTCManager.createOffer();
        });
    }

    @Override
    public void onCallRejected(JSONObject data) {

        CallStateManager.getInstance().isCallActive = false;
        CallStateManager.getInstance().isCallEnded = true;
        CallStateManager.getInstance().currentCallId = "";
        CallStateManager.getInstance().save(this);

        NotificationManagerCompat.from(this)
                .cancel(MyFirebaseMessagingService.CALL_NOTIFICATION_ID);

        stopService(new Intent(this, CallRingtoneService.class));

        runOnUiThread(() -> {

            stopOutgoingRingtone();
            autoEndHandler.removeCallbacks(autoEndRunnable);

            stopCallTimer();

            Toast.makeText(this, "Call rejected", Toast.LENGTH_SHORT).show();

            if (webRTCManager != null) {
                webRTCManager.close();
            }

            finish();

        });

    }


    @Override
    public void onCallEnded(JSONObject data) {
        Log.d("CALL_DEBUG", "onCallEnded from socket - checking if reconnecting");

        // ==== FIX: Check if WebRTC is still trying to reconnect ====
        if (webRTCManager != null && webRTCManager.getPeerConnection() != null) {
            PeerConnection.IceConnectionState state =
                    webRTCManager.getPeerConnection().iceConnectionState();
            Log.d("CALL_DEBUG", "ICE state when server ended: " + state);

            // If ICE is in reconnecting state, ignore server end
            if (state == PeerConnection.IceConnectionState.CHECKING ||
                    state == PeerConnection.IceConnectionState.NEW ||
                    state == PeerConnection.IceConnectionState.DISCONNECTED) {
                Log.d("CALL_DEBUG", "Ignoring server call:end - ICE still reconnecting");
                return;
            }
        }


        PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
        if (!pm.isInteractive()) {
            Log.d("CALL_DEBUG", "Screen is off - delaying call end processing");
            // Post delayed check
            new Handler().postDelayed(() -> {
                if (!isFinishing() && !callEndingInProgress) {
                    Log.d("CALL_DEBUG", "Delayed call end check - still active, ignoring");
                }
            }, 5000);
            return;
        }

        Log.d("CALL_DEBUG", "isCallConnected: " + isCallConnected);
        Log.d("CALL_DEBUG", "timerRunning: " + timerRunning);

        CallStateManager.getInstance().isCallActive = false;
        CallStateManager.getInstance().isCallEnded = true;
        CallStateManager.getInstance().currentCallId = "";
        CallStateManager.getInstance().save(this);

        NotificationManagerCompat.from(this)
                .cancel(MyFirebaseMessagingService.CALL_NOTIFICATION_ID);

        stopService(new Intent(this, CallRingtoneService.class));

        runOnUiThread(() -> {
            stopOutgoingRingtone();
            autoEndHandler.removeCallbacks(autoEndRunnable);
            stopCallTimer();

            if (webRTCManager != null) {
                webRTCManager.close();
            }

            audioManager.setMode(AudioManager.MODE_NORMAL);
            audioManager.setSpeakerphoneOn(false);
            audioManager.setMicrophoneMute(false);

            Log.d("CALL_DEBUG", "myIsFav at endCall: " + myIsFav);
            handleCallEndUI();
        });
    }

    private void startCall() {
        if (isCallStarted) return;

        if (!SocketManager.getInstance().isConnected()) {
            Log.e("CALL_DEBUG", "Socket not connected yet, delaying call...");
            new Handler().postDelayed(this::startCall, 1000);
            return;
        }

        isCallStarted = true;

        try {
            JSONObject obj = new JSONObject();
            obj.put("targetUserId", userId);
            obj.put("callType", "voice");
            obj.put("source", "gt");

            SocketManager.getInstance().emit("call:start", obj);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean hasRecordAudioPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != RC_RECORD_AUDIO) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startWebRtcSession();
        } else {
            Toast.makeText(this, "Microphone permission is required for calls", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void startWebRtcSession() {

        if (webRtcSessionStarted && webRTCManager != null) {
            Log.d("CALL_DEBUG", "WebRTC already initialized");
            return;
        }
        webRtcSessionStarted = true;

        if (webRTCManager == null) {
            webRTCManager = new WebRTCManager();
            webRTCManager.init(this);
        }

        webRTCManager.setConnectionStateListener(new WebRTCManager.ConnectionStateListener() {

            @Override
            public void onIceConnected() {

                runOnUiThread(() -> {

                    Log.d("CALL_DEBUG", "ICE CONNECTED");

                    // remove disconnect timeout
                    if (iceTimeoutRunnable != null) {
                        iceHandler.removeCallbacks(iceTimeoutRunnable);
                    }

                    audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);

                    isCallConnected = true;

                    if (tvCalling != null) {
                        tvCalling.setText("Connected");
                    }

                    new Handler().postDelayed(() -> {
                        setAudioState(AudioState.EARPIECE);
                    }, 300);

                    // prevent multiple timers
                    if (!timerRunning) {
                        startCallTimer();
                    }
                });
            }


            @Override
            public void onIceDisconnected() {
                runOnUiThread(() -> {
                    Log.d("CALL_DEBUG", "ICE DISCONNECTED - waiting for auto-reconnect");
                    isCallConnected = false;

                    if (tvCalling != null) {
                        tvCalling.setText("Reconnecting...");
                    }

                    // remove old callback
                    if (iceTimeoutRunnable != null) {
                        iceHandler.removeCallbacks(iceTimeoutRunnable);
                        iceTimeoutRunnable = null;
                    }

                });
            }

            @Override
            public void onIceFailed() {

                runOnUiThread(() -> {

                    Log.e("CALL_DEBUG", "ICE FAILED");

                    if (!callEndingInProgress) {

                        Toast.makeText(
                                AudioCallActivity.this,
                                "Connection failed",
                                Toast.LENGTH_SHORT
                        ).show();

                        endCall(false);
                    }
                });
            }
        });

        if (!isReceiver) {
            webRTCManager.createPeerConnection(userId);
            startCall();
            if (SocketManager.getInstance().isConnected() && tvCalling != null && !timerRunning) {
                tvCalling.setText("Ringing…");
            }
            startOutgoingRingtone();

            autoEndRunnable = () -> {
                Toast.makeText(this, "Call not answered", Toast.LENGTH_SHORT).show();
                endCall(false);
            };

            autoEndHandler.postDelayed(autoEndRunnable, 60000);
        }
    }


    @Override
    protected void onStart() {
        super.onStart();

        // ==== FIX: Remove first, then add to avoid duplicates ====
        SocketManager.getInstance().removeListener(this);
        SocketManager.getInstance().addListener(this);

        Log.d("CALL_DEBUG", "Listener re-registered in onStart");

//        SocketManager.getInstance().addListener(this);
        if (!isReceiver && webRtcSessionStarted && tvCalling != null && !timerRunning) {
            if (SocketManager.getInstance().isConnected()) {
                tvCalling.setText("Ringing…");
            }
        }
    }


    @Override
    protected void onStop() {
        super.onStop();

        // ==== FIX: If isFinishing() is false, system might destroy us ====
        // Save state for possible recreation
        if (!isFinishing() && !callEndingInProgress) {
            Log.d("CALL_DEBUG", "onStop - not finishing, might be system kill");
            // Don't cleanup WebRTC here
        }
    }


    @Override
    public void onCallOffer(JSONObject data) {

        try {

            callerId = data.getInt("callerId");

            JSONObject sdpObj = data.getJSONObject("sdp");
            String sdp = sdpObj.getString("sdp");

            stopOutgoingRingtone();
            autoEndHandler.removeCallbacks(autoEndRunnable);

            runOnUiThread(() -> {

                if (webRTCManager == null) {
                    return;
                }

                if (webRTCManager.getPeerConnection() == null) {
                    webRTCManager.createPeerConnection(callerId);
                }
//                if (!isCallConnected) {
////                    isCallConnected = true;
////                    startCallTimer();
//                }


                webRTCManager.onRemoteOffer(sdp, callerId);
                if (tvCalling != null && !timerRunning) {
                    tvCalling.setText("Connecting…");
                }
                callTimeoutHandler.removeCallbacksAndMessages(null);

            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onCallAnswer(JSONObject data) {

        try {

            JSONObject sdpObj = data.getJSONObject("sdp");
            String sdp = sdpObj.getString("sdp");

            stopOutgoingRingtone();
            autoEndHandler.removeCallbacks(autoEndRunnable);

            runOnUiThread(() -> {

                if (webRTCManager == null) {
                    return;
                }
                webRTCManager.onRemoteAnswer(sdp);

//                if (!isCallConnected) {
////                    isCallConnected = true;
////                    startCallTimer();
//                }

                if (tvCalling != null && !timerRunning) {
                    tvCalling.setText("Connecting…");
                }
                callTimeoutHandler.removeCallbacksAndMessages(null);

            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void onCallBusy(JSONObject data) {

        runOnUiThread(() -> {


            if (isFav != 1) {

                Toast.makeText(this, "User is busy", Toast.LENGTH_SHORT).show();

                if (webRTCManager != null) {
                    webRTCManager.close();
                }

                finish();
                return;
            }

            View view = getLayoutInflater().inflate(R.layout.dialog_waitlist, null);

            MaterialButton btnJoin = view.findViewById(R.id.btnJoin);
            MaterialButton btnCancel = view.findViewById(R.id.btnCancel);

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setView(view)
                    .setCancelable(false)
                    .create();

            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            btnJoin.setOnClickListener(v -> {

                viewModel.joinWaitlist(userId)
                        .observe(this, resource -> {

                            if (resource == null) return;

                            switch (resource.status) {

                                case LOADING:
                                    Toast.makeText(this,
                                            "Joining waitlist...",
                                            Toast.LENGTH_SHORT).show();
                                    break;

                                case SUCCESS:

                                    Toast.makeText(this,
                                            resource.data.getMessage(),
                                            Toast.LENGTH_LONG).show();

                                    dialog.dismiss();

                                    if (webRTCManager != null) {
                                        webRTCManager.close();
                                    }

                                    finish();
                                    break;

                                case ERROR:

                                    Toast.makeText(this,
                                            resource.message,
                                            Toast.LENGTH_LONG).show();
                                    break;
                            }

                        });

            });

            btnCancel.setOnClickListener(v -> {

                dialog.dismiss();

                if (webRTCManager != null) {
                    webRTCManager.close();
                }

                finish();

            });

            dialog.show();

        });

    }

    @Override
    public void onCallConnected(JSONObject data) {
        runOnUiThread(() -> {
            tvCalling.setText("Connected");
        });
    }

    @Override
    public void onCallFailed(JSONObject data) {
        runOnUiThread(() -> {
            String reason = data.optString("reason");

            Toast.makeText(this, "Call failed: " + reason, Toast.LENGTH_SHORT).show();

            endCall(true);
        });
    }

    @Override
    public void onUnreadCountsSync(JSONObject data) {

    }

    @Override
    public void onIceCandidate(JSONObject data) {

        try {

            JSONObject candidateObj = data.getJSONObject("candidate");

            String candidate = candidateObj.getString("candidate");
            String sdpMid = candidateObj.optString("sdpMid", "");
            int sdpMLineIndex = candidateObj.optInt("sdpMLineIndex", 0);


            runOnUiThread(() -> {

                if (webRTCManager == null) {
                    return;
                }
                webRTCManager.addIceCandidate(
                        sdpMid,
                        sdpMLineIndex,
                        candidate
                );

            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onNotificationRemoved(JSONObject data) {

    }


    @Override
    protected void onDestroy() {
        super.onDestroy();

        isInPipGlobal = false;
        isRunning = false;

        SocketManager.getInstance().removeListener(this);
        stopOutgoingRingtone();
        autoEndHandler.removeCallbacksAndMessages(null);
        releaseProximity();
        audioManager.stopBluetoothSco();
        audioManager.setBluetoothScoOn(false);


        if (callEndingInProgress) {
            Log.d("CALL_DEBUG", "onDestroy - user ended call, closing WebRTC");
            if (webRTCManager != null) {
                webRTCManager.close();
                webRTCManager = null;
            }
        } else {
            Log.d("CALL_DEBUG", "onDestroy - system destroyed, keeping WebRTC alive");

            if (webRTCManager != null) {
                webRTCManager.setConnectionStateListener(null);
            }
        }

        if (screenReceiver != null) {
            unregisterReceiver(screenReceiver);
        }
    }


    private void showFeedbackDialog() {

        View view = getLayoutInflater().inflate(R.layout.dialog_feedback, null);

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        EditText message = view.findViewById(R.id.etMessage);
        MaterialButton submit = view.findViewById(R.id.btnSubmit);
        ImageView cross = view.findViewById(R.id.cross);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create();

        cross.setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        submit.setOnClickListener(v -> {

            int rating = (int) ratingBar.getRating();

            if (rating == 0) {
                rating = 5;
            }

            String msg = message.getText().toString().trim();

            viewModel.sendFeedback(userId, msg, rating)
                    .observe(this, resource -> {

                        if (resource == null) return;

                        switch (resource.status) {

                            case LOADING:
                                Toast.makeText(this, "Please wait Submitting...", Toast.LENGTH_SHORT).show();
                                break;

                            case SUCCESS:
                                Toast.makeText(this,
                                        resource.data.getMessage(),
                                        Toast.LENGTH_LONG).show();

                                dialog.dismiss();
                                finish();
                                break;

                            case ERROR:

                                Toast.makeText(this,
                                        resource.message,
                                        Toast.LENGTH_LONG).show();
                                break;
                        }

                    });

        });

        dialog.show();
    }


    private void showNoteDialog() {


        View view = getLayoutInflater().inflate(R.layout.dialog_note, null);

        EditText noteEdit = view.findViewById(R.id.etMessage);
        MaterialButton confirmBtn = view.findViewById(R.id.btnSubmit);
        ImageView cross = view.findViewById(R.id.cross);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .create();

        cross.setOnClickListener(v -> {
            dialog.dismiss();
            showFeedbackDialog();
        });

        confirmBtn.setOnClickListener(v -> {

            String note = noteEdit.getText().toString().trim();

            if (note.isEmpty()) {
                Toast.makeText(this, "Please enter note", Toast.LENGTH_SHORT).show();
                return;
            }


            viewModel.addCallNote(userId, callerId, note)
                    .observe(this, resource -> {

                        if (resource == null) return;

                        switch (resource.status) {

                            case LOADING:
                                Toast.makeText(this, "Please wait Saving note...", Toast.LENGTH_SHORT).show();
                                break;

                            case SUCCESS:

                                Toast.makeText(this,
                                        resource.data.getMessage(),
                                        Toast.LENGTH_LONG).show();

                                dialog.dismiss();
                                showFeedbackDialog();

                                break;

                            case ERROR:

                                Toast.makeText(this,
                                        resource.message,
                                        Toast.LENGTH_LONG).show();
                                break;
                        }

                    });

        });

        dialog.show();
    }


    private void getMyProfile() {

        userLoginData user = SharedPref.getInstance(this).getUser();
        int myId = user.getId();

        viewModel.getProfile(myId).observe(this, resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS) {

                ProfileResponse response = resource.data;

                if (response != null && response.getUserProfile() != null) {

                    myIsFav = response.getUserProfile().getIsFav();
                }
            }

        });
    }

}