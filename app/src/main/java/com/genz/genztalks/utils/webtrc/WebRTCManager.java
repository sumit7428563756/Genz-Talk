package com.genz.genztalks.utils.webtrc;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.genz.genztalks.helper.SimpleSdpObserver;
import com.genz.genztalks.utils.socket.SocketManager;

import org.json.JSONObject;
import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.DataChannel;
import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.MediaConstraints;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.RtpTransceiver;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;

import java.util.ArrayList;
import java.util.List;

public class WebRTCManager {
    private static final String TAG = "WebRTCManager";
    private static volatile boolean peerConnectionFactoryInitialized = false;
    private PeerConnectionFactory factory;
    private PeerConnection peerConnection;
    private EglBase eglBase;
    private AudioTrack localAudioTrack;
    private AudioSource localAudioSource;
    private int targetUserId;
    List<IceCandidate> pendingCandidates = new ArrayList<>();
    boolean isRemoteSdpSet = false;
    private final List<IceCandidate> queuedCandidates = new ArrayList<>();
    private boolean remoteDescriptionSet = false;
    private int iceRestartAttempts = 0;
    private boolean iceConnectedNotified = false;
    private ConnectionStateListener connectionStateListener;

    // Handler for delayed disconnect notification
    private final Handler disconnectHandler = new Handler(Looper.getMainLooper());
    private Runnable disconnectRunnable;

    public interface ConnectionStateListener {
        void onIceConnected();

        void onIceDisconnected();

        void onIceFailed();
    }

    public void setConnectionStateListener(ConnectionStateListener listener) {
        this.connectionStateListener = listener;
    }

    public void init(Context context) {
        if (!peerConnectionFactoryInitialized) {
            synchronized (WebRTCManager.class) {
                if (!peerConnectionFactoryInitialized) {
                    PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(context.getApplicationContext()).setEnableInternalTracer(false).createInitializationOptions());
                    peerConnectionFactoryInitialized = true;
                }
            }
        }
        eglBase = EglBase.create();
        factory = PeerConnectionFactory.builder().setOptions(new PeerConnectionFactory.Options()).createPeerConnectionFactory();
    }

    public void createPeerConnection(int targetUserId) {

        if (peerConnection != null) {
            Log.d(TAG, "Peer already exists");
            return;
        }


        this.targetUserId = targetUserId;
//        disposePeerConnectionOnly();
        List<PeerConnection.IceServer> iceServers = new ArrayList<>();
        iceServers.add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer());
        iceServers.add(PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer());
        PeerConnection.IceServer turn = PeerConnection.IceServer.builder("turn:openrelay.metered.ca:443?transport=tcp").setUsername("openrelayproject").setPassword("openrelayproject").createIceServer();
        iceServers.add(turn);
        PeerConnection.RTCConfiguration config = new PeerConnection.RTCConfiguration(iceServers);
        config.sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN;
        config.continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY;
        // ==== FIX: Enable ICE candidate pool for faster reconnection ====
        config.iceCandidatePoolSize = 10;
        peerConnection = factory.createPeerConnection(config, peerConnectionObserver);
        if (peerConnection == null) {
            Log.e(TAG, "createPeerConnection returned null");
            return;
        }
        iceRestartAttempts = 0;
        iceConnectedNotified = false;
        startLocalAudio();
    }



    private void disposePeerConnectionOnly() {
        // Cancel any pending disconnect notification
        if (disconnectRunnable != null) {
            disconnectHandler.removeCallbacks(disconnectRunnable);
            disconnectRunnable = null;
        }
        queuedCandidates.clear();
        remoteDescriptionSet = false;
        iceRestartAttempts = 0;
        iceConnectedNotified = false;
        if (localAudioTrack != null) {
            localAudioTrack.dispose();
            localAudioTrack = null;
        }
        if (localAudioSource != null) {
            localAudioSource.dispose();
            localAudioSource = null;
        }
        if (peerConnection != null) {
            peerConnection.dispose();
            peerConnection = null;
        }
    }

    private final PeerConnection.Observer peerConnectionObserver = new PeerConnection.Observer() {
        @Override
        public void onIceCandidate(IceCandidate candidate) {
            try {
                JSONObject candidateObj = new JSONObject();
                candidateObj.put("candidate", candidate.sdp);
                candidateObj.put("sdpMid", candidate.sdpMid);
                candidateObj.put("sdpMLineIndex", candidate.sdpMLineIndex);
                JSONObject obj = new JSONObject();
                obj.put("targetUserId", targetUserId);
                obj.put("candidate", candidateObj);
                SocketManager.getInstance().emit("call:ice", obj);
            } catch (Exception e) {
                Log.e(TAG, "onIceCandidate emit failed", e);
            }
        }



        @Override
        public void onIceConnectionChange(PeerConnection.IceConnectionState state) {
            Log.d(TAG, "ICE state: " + state);

            if (state == PeerConnection.IceConnectionState.CONNECTED ||
                    state == PeerConnection.IceConnectionState.COMPLETED) {

                // ==== FIX: Cancel any pending disconnect notification ====
                if (disconnectRunnable != null) {
                    disconnectHandler.removeCallbacks(disconnectRunnable);
                    disconnectRunnable = null;
                    Log.d(TAG, "ICE reconnected - cancelled disconnect delay");
                }

                if (!iceConnectedNotified && connectionStateListener != null) {
                    iceConnectedNotified = true;
                    connectionStateListener.onIceConnected();
                }
            }

            if (state == PeerConnection.IceConnectionState.DISCONNECTED) {
                // ==== FIX: Don't immediately notify - wait 8 seconds for auto-reconnect ====
                if (disconnectRunnable != null) {
                    disconnectHandler.removeCallbacks(disconnectRunnable);
                }

                disconnectRunnable = () -> {
                    // Check if still disconnected after delay
                    if (peerConnection != null &&
                            (peerConnection.iceConnectionState() == PeerConnection.IceConnectionState.DISCONNECTED ||
                                    peerConnection.iceConnectionState() == PeerConnection.IceConnectionState.FAILED)) {

                        Log.w(TAG, "Still disconnected after grace period, notifying listener");
                        if (connectionStateListener != null) {
                            connectionStateListener.onIceDisconnected();
                        }
                    } else {
                        Log.d(TAG, "Reconnected during grace period, no notification needed");
                    }
                    disconnectRunnable = null;
                };

                // 8 second grace period - WebRTC usually reconnects within 3-5 seconds
                disconnectHandler.postDelayed(disconnectRunnable, 8000);

                // Reset flag so next CONNECTED triggers listener again
                iceConnectedNotified = false;
            }

            if (state == PeerConnection.IceConnectionState.FAILED) {
                // ==== FIX: Cancel disconnect delay since we're handling FAILED ====
                if (disconnectRunnable != null) {
                    disconnectHandler.removeCallbacks(disconnectRunnable);
                    disconnectRunnable = null;
                }

                if (peerConnection != null && iceRestartAttempts < 2) {
                    iceRestartAttempts++;
                    try {
                        restartIce();
                        Log.w(TAG, "ICE FAILED — attempting restartIce() attempt " + iceRestartAttempts);
                        return;
                    } catch (Throwable t) {
                        Log.e(TAG, "restartIce not supported or failed", t);
                    }
                }
                if (connectionStateListener != null) {
                    connectionStateListener.onIceFailed();
                }
            }
        }

        public void restartIce() {

            if (peerConnection == null) {
                return;
            }

            try {

                peerConnection.restartIce();

                MediaConstraints constraints = new MediaConstraints();

                constraints.mandatory.add(
                        new MediaConstraints.KeyValuePair(
                                "IceRestart",
                                "true"
                        )
                );

                peerConnection.createOffer(new SimpleSdpObserver() {

                    @Override
                    public void onCreateSuccess(SessionDescription sessionDescription) {

                        peerConnection.setLocalDescription(
                                new SimpleSdpObserver() {

                                    @Override
                                    public void onSetSuccess() {

                                        emitOffer(sessionDescription);

                                        Log.d(TAG, "ICE restart offer sent");
                                    }
                                },
                                sessionDescription
                        );
                    }

                    @Override
                    public void onCreateFailure(String s) {
                        Log.e(TAG, "ICE restart offer failed: " + s);
                    }

                }, constraints);

            } catch (Exception e) {
                Log.e(TAG, "restartIce error", e);
            }
        }

        @Override
        public void onTrack(RtpTransceiver transceiver) {
            if (transceiver.getReceiver().track() instanceof AudioTrack) {
                AudioTrack remoteAudioTrack = (AudioTrack) transceiver.getReceiver().track();
                remoteAudioTrack.setEnabled(true);
            }
        }

        @Override
        public void onIceCandidatesRemoved(IceCandidate[] candidates) {
        }

        @Override
        public void onDataChannel(DataChannel dataChannel) {
        }

        @Override
        public void onRenegotiationNeeded() {
        }

        @Override
        public void onIceConnectionReceivingChange(boolean receiving) {
        }

        @Override
        public void onIceGatheringChange(PeerConnection.IceGatheringState state) {
        }

        @Override
        public void onSignalingChange(PeerConnection.SignalingState state) {
        }

        @Override
        public void onAddStream(org.webrtc.MediaStream mediaStream) {
        }

        @Override
        public void onRemoveStream(org.webrtc.MediaStream mediaStream) {
        }
    };

    public PeerConnection getPeerConnection() {
        return peerConnection;
    }

    private void startLocalAudio() {
        if (peerConnection == null || factory == null) {
            return;
        }
        MediaConstraints audioConstraints = new MediaConstraints();
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googEchoCancellation", "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googAutoGainControl", "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googNoiseSuppression", "true"));
        audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googHighpassFilter", "true"));
        localAudioSource = factory.createAudioSource(audioConstraints);
        localAudioTrack = factory.createAudioTrack("LOCAL_AUDIO", localAudioSource);
        List<String> streamIds = new ArrayList<>();
        streamIds.add("AUDIO_STREAM");
        peerConnection.addTrack(localAudioTrack, streamIds);
        localAudioTrack.setEnabled(true);
    }

    public void createOffer() {
        if (peerConnection == null) {
            Log.e(TAG, "createOffer: no peer connection");
            return;
        }
        MediaConstraints constraints = new MediaConstraints();
        peerConnection.createOffer(new SdpObserver() {
            @Override
            public void onCreateSuccess(SessionDescription sdp) {
                peerConnection.setLocalDescription(new SimpleSdpObserver() {
                    @Override
                    public void onSetSuccess() {
                        emitOffer(sdp);
                    }

                    @Override
                    public void onSetFailure(String s) {
                        Log.e(TAG, "setLocalDescription (offer) failed: " + s);
                        if (connectionStateListener != null) {
                            connectionStateListener.onIceFailed();
                        }
                    }
                }, sdp);
            }

            @Override
            public void onSetSuccess() {
            }

            @Override
            public void onCreateFailure(String s) {
                Log.e(TAG, "createOffer failed: " + s);
                if (connectionStateListener != null) {
                    connectionStateListener.onIceFailed();
                }
            }

            @Override
            public void onSetFailure(String s) {
            }
        }, constraints);
    }

    private void emitOffer(SessionDescription sdp) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("targetUserId", targetUserId);
            JSONObject sdpObj = new JSONObject();
            sdpObj.put("type", "offer");
            sdpObj.put("sdp", sdp.description);
            obj.put("sdp", sdpObj);
            SocketManager.getInstance().emit("call:offer", obj);
        } catch (Exception e) {
            Log.e(TAG, "emitOffer failed", e);
        }
    }

    public void onRemoteOffer(String sdp, int callerId) {
        if (peerConnection == null) {
            Log.e(TAG, "onRemoteOffer: no peer connection");
            return;
        }
        SessionDescription offer = new SessionDescription(SessionDescription.Type.OFFER, sdp);
        peerConnection.setRemoteDescription(new SimpleSdpObserver() {
            @Override
            public void onSetSuccess() {
                remoteDescriptionSet = true;
                drainQueuedCandidates();
                MediaConstraints constraints = new MediaConstraints();
                peerConnection.createAnswer(new SdpObserver() {
                    @Override
                    public void onCreateSuccess(SessionDescription answer) {
                        peerConnection.setLocalDescription(new SimpleSdpObserver() {
                            @Override
                            public void onSetSuccess() {
                                emitAnswer(answer, callerId);
                            }

                            @Override
                            public void onSetFailure(String s) {
                                Log.e(TAG, "setLocalDescription (answer) failed: " + s);
                                if (connectionStateListener != null) {
                                    connectionStateListener.onIceFailed();
                                }
                            }
                        }, answer);
                    }

                    @Override
                    public void onSetSuccess() {
                    }

                    @Override
                    public void onCreateFailure(String s) {
                        Log.e(TAG, "createAnswer failed: " + s);
                        if (connectionStateListener != null) {
                            connectionStateListener.onIceFailed();
                        }
                    }

                    @Override
                    public void onSetFailure(String s) {
                    }
                }, constraints);
            }

            @Override
            public void onSetFailure(String s) {
                Log.e(TAG, "setRemoteDescription (offer) failed: " + s);
                if (connectionStateListener != null) {
                    connectionStateListener.onIceFailed();
                }
            }
        }, offer);
    }

    private void emitAnswer(SessionDescription answer, int callerId) {
        try {
            JSONObject obj = new JSONObject();
            JSONObject sdpObj = new JSONObject();
            sdpObj.put("type", "answer");
            sdpObj.put("sdp", answer.description);
            obj.put("callerId", callerId);
            obj.put("sdp", sdpObj);
            SocketManager.getInstance().emit("call:answer", obj);
        } catch (Exception e) {
            Log.e(TAG, "emitAnswer failed", e);
        }
    }

    public void onRemoteAnswer(String sdp) {
        if (peerConnection == null) {
            Log.e(TAG, "onRemoteAnswer: no peer connection");
            return;
        }
        SessionDescription answer = new SessionDescription(SessionDescription.Type.ANSWER, sdp);
        peerConnection.setRemoteDescription(new SimpleSdpObserver() {
            @Override
            public void onSetSuccess() {
                remoteDescriptionSet = true;
                drainQueuedCandidates();
            }

            @Override
            public void onSetFailure(String s) {
                Log.e(TAG, "setRemoteDescription (answer) failed: " + s);
                if (connectionStateListener != null) {
                    connectionStateListener.onIceFailed();
                }
            }
        }, answer);
    }

    private void drainQueuedCandidates() {
        for (IceCandidate c : queuedCandidates) {
            if (peerConnection != null) {
                peerConnection.addIceCandidate(c);
            }
        }
        queuedCandidates.clear();
    }

    public void addIceCandidate(String sdpMid, int sdpMLineIndex, String candidate) {
        if (peerConnection == null) {
            Log.w(TAG, "addIceCandidate: peer connection null");
            return;
        }
        IceCandidate iceCandidate = new IceCandidate(sdpMid, sdpMLineIndex, candidate);
        if (!remoteDescriptionSet) {
            queuedCandidates.add(iceCandidate);
            return;
        }
        peerConnection.addIceCandidate(iceCandidate);
    }

    public void setMicEnabled(boolean enabled) {
        if (localAudioTrack != null) {
            localAudioTrack.setEnabled(enabled);
        }
    }

    public void close() {
        connectionStateListener = null;
        // Cancel any pending disconnect notification
        if (disconnectRunnable != null) {
            disconnectHandler.removeCallbacks(disconnectRunnable);
            disconnectRunnable = null;
        }
        disposePeerConnectionOnly();
        if (factory != null) {
            factory.dispose();
            factory = null;
        }
        if (eglBase != null) {
            eglBase.release();
            eglBase = null;
        }
    }
}