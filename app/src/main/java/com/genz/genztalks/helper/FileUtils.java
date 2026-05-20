package com.genz.genztalks.helper;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class FileUtils {

    public static File getFileFromUri(Context context, Uri uri) throws Exception {

        String fileName = "upload_" + System.currentTimeMillis();

        String extension = "";

        String mimeType = context.getContentResolver().getType(uri);

        if (mimeType != null) {
            if (mimeType.equals("image/jpeg")) extension = ".jpg";
            else if (mimeType.equals("image/png")) extension = ".png";
            else if (mimeType.equals("video/mp4")) extension = ".mp4";
        }

        File tempFile = new File(context.getCacheDir(), fileName + extension);

        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        OutputStream outputStream = new FileOutputStream(tempFile);

        byte[] buffer = new byte[4096];
        int read;

        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }

        outputStream.flush();
        outputStream.close();
        inputStream.close();

        return tempFile;
    }
}