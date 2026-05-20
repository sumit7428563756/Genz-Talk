package com.genz.genztalks.utils.firebase;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

import com.genz.genztalks.R;

public class CallRingtoneService extends Service {

    private MediaPlayer mediaPlayer;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {


        startForeground(101,
                new NotificationCompat.Builder(this, "call_channel")
                        .setSmallIcon(R.drawable.logo)
                        .setContentTitle("Incoming Call")
                        .setContentText("Ringing...")
                        .setPriority(NotificationCompat.PRIORITY_MAX)
                        .setCategory(NotificationCompat.CATEGORY_CALL)
                        .setOngoing(true)
                        .build()
        );

        // Then handle media player
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, R.raw.incoming_call);
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        } else if (!mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}