package com.genz.genztalks.di;

import android.app.Application;
import android.content.pm.ApplicationInfo;
import android.util.Log;

import com.genz.genztalks.helper.AppLifecycleObserver;
import com.genz.genztalks.helper.AppLifecycleTracker;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.bluetooth.BluetoothAudioManager;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallManager;

import androidx.lifecycle.ProcessLifecycleOwner;

import java.security.SecureRandom;
import java.security.cert.X509Certificate;

import dagger.hilt.android.HiltAndroidApp;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;


@HiltAndroidApp
public class MyApp extends Application {


    @Override
    public void onCreate() {
        super.onCreate();

        boolean isDebuggable = (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (isDebuggable) {
            configureUnsafeSslForDebug();
        }

        CallManager.init(this).start();
        BluetoothAudioManager.getInstance(this);

        String token = SharedPref.getInstance(this).getToken();

        registerActivityLifecycleCallbacks(new AppLifecycleTracker());

        if (token != null) {
            SocketManager.getInstance().connect(token);
        }
        ProcessLifecycleOwner.get().getLifecycle()
                .addObserver(new AppLifecycleObserver(this));
    }

    private void configureUnsafeSslForDebug() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        @Override
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {
                        }

                        @Override
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {
                        }

                        @Override
                        public X509Certificate[] getAcceptedIssuers() {
                            return new X509Certificate[0];
                        }
                    }
            };

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllCerts, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());

            HostnameVerifier allowAllHosts = new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            };
            HttpsURLConnection.setDefaultHostnameVerifier(allowAllHosts);
        } catch (Exception e) {
            Log.e("MyApp", "Failed to configure global debug trust-all SSL", e);
        }
    }


}
