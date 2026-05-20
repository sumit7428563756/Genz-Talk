package com.genz.genztalks.utils;

import android.content.Context;
import android.media.MediaRecorder;

import java.io.File;

public class VoiceRecorder {

    private MediaRecorder recorder;
    private String filePath;

    public String start(Context context) {

        File dir = new File(context.getCacheDir(), "voice");

        if (!dir.exists()) {
            dir.mkdirs();
        }

        filePath = dir.getAbsolutePath() +
                "/voice_" + System.currentTimeMillis() + ".m4a";

        recorder = new MediaRecorder();

        recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        recorder.setOutputFile(filePath);

        try {
            recorder.prepare();
            recorder.start();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return filePath;
    }

    public String stop() {

        try {

            if (recorder != null) {
                recorder.stop();
                recorder.release();
                recorder = null;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return filePath;
    }
}