package com.genz.genztalks.utils.bluetooth;

import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Build;
import android.util.Log;

public class BluetoothAudioManager {

    private static BluetoothAudioManager instance;

    private final AudioManager audioManager;

    private boolean isBluetoothConnected = false;

    private BluetoothAudioManager(Context context) {

        audioManager =
                (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        registerAudioDeviceCallback();
    }

    public static synchronized BluetoothAudioManager getInstance(Context context) {

        if (instance == null) {
            instance = new BluetoothAudioManager(
                    context.getApplicationContext()
            );
        }

        return instance;
    }

    private void registerAudioDeviceCallback() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }

        audioManager.registerAudioDeviceCallback(
                new AudioDeviceCallback() {

                    @Override
                    public void onAudioDevicesAdded(AudioDeviceInfo[] addedDevices) {

                        for (AudioDeviceInfo device : addedDevices) {

                            if (isBluetoothDevice(device)) {

                                isBluetoothConnected = true;

                                Log.d("BT_AUDIO", "Bluetooth Connected");

                                routeAudioToBluetooth();
                            }
                        }
                    }

                    @Override
                    public void onAudioDevicesRemoved(AudioDeviceInfo[] removedDevices) {

                        for (AudioDeviceInfo device : removedDevices) {

                            if (isBluetoothDevice(device)) {

                                isBluetoothConnected = false;

                                Log.d("BT_AUDIO", "Bluetooth Disconnected");

                                routeAudioToSpeaker();
                            }
                        }
                    }
                },
                null
        );

        checkExistingDevices();
    }

    private void checkExistingDevices() {

        AudioDeviceInfo[] devices =
                audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);

        for (AudioDeviceInfo device : devices) {

            if (isBluetoothDevice(device)) {

                isBluetoothConnected = true;

                routeAudioToBluetooth();

                return;
            }
        }
    }

    private boolean isBluetoothDevice(AudioDeviceInfo device) {

        return device.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                || device.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_SCO;
    }

    public void routeAudioToBluetooth() {

        audioManager.setSpeakerphoneOn(false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            for (AudioDeviceInfo device :
                    audioManager.getAvailableCommunicationDevices()) {

                if (isBluetoothDevice(device)) {

                    audioManager.setCommunicationDevice(device);

                    break;
                }
            }

        } else {

            audioManager.startBluetoothSco();
            audioManager.setBluetoothScoOn(true);
        }
    }

    public void routeAudioToSpeaker() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            audioManager.clearCommunicationDevice();

        } else {

            audioManager.stopBluetoothSco();
            audioManager.setBluetoothScoOn(false);
        }

        audioManager.setSpeakerphoneOn(true);
    }

    public boolean isBluetoothConnected() {
        return isBluetoothConnected;
    }
}