package com.genz.genztalks.network;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.util.Log;

import com.genz.genztalks.utils.SharedPref;

import java.io.IOException;
import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

import javax.inject.Named;
import javax.inject.Singleton;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

@Module
@InstallIn(SingletonComponent.class)
public class NetworkModule {

    private static final String TAG = "NETWORK";

    @Provides
    @Singleton
    public static HttpLoggingInterceptor provideLoggingInterceptor(
            @ApplicationContext Context context
    ) {

        HttpLoggingInterceptor interceptor =
                new HttpLoggingInterceptor(message ->
                        Log.d("API_LOG", message)
                );

        boolean isDebug =
                (context.getApplicationInfo().flags
                        & ApplicationInfo.FLAG_DEBUGGABLE) != 0;

//        interceptor.setLevel(
//                isDebug
//                        ? HttpLoggingInterceptor.Level.BODY
//                        : HttpLoggingInterceptor.Level.NONE
//        );

        if (isDebug) {

            // SAFE
            interceptor.setLevel(HttpLoggingInterceptor.Level.HEADERS);

        } else {

            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }


        return interceptor;
    }

    @Provides
    @Singleton
    public static OkHttpClient provideOkHttpClient(
            @ApplicationContext Context context,
            HttpLoggingInterceptor loggingInterceptor
    ) {

        boolean isDebug =
                (context.getApplicationInfo().flags
                        & ApplicationInfo.FLAG_DEBUGGABLE) != 0;

        OkHttpClient.Builder builder = new OkHttpClient.Builder();

        // =========================
        // AUTH INTERCEPTOR
        // =========================
        builder.addInterceptor(chain -> {

            Request original = chain.request();

            String token = SharedPref
                    .getInstance(context)
                    .getToken();

            Request.Builder requestBuilder = original.newBuilder()
                    .header("Accept", "application/json");

            if (token != null && !token.isEmpty()) {
                requestBuilder.header(
                        "Authorization",
                        "Bearer " + token
                );
            }

            return chain.proceed(requestBuilder.build());
        });

        // =========================
        // STATUS LOGGER
        // =========================
        builder.addInterceptor(new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {

                Request request = chain.request();

                long start = System.currentTimeMillis();

                Response response = chain.proceed(request);

                long end = System.currentTimeMillis();

                Log.d(
                        "API_STATUS",
                        "URL: " + request.url()
                                + "\nMethod: " + request.method()
                                + "\nCode: " + response.code()
                                + "\nMessage: " + response.message()
                                + "\nTime: " + (end - start) + " ms"
                );

                return response;
            }
        });

        // =========================
        // LOGGING
        // =========================
        builder.addInterceptor(loggingInterceptor);

        // =========================
        // TIMEOUTS
        // =========================
        builder.connectTimeout(60, TimeUnit.SECONDS);
        builder.readTimeout(60, TimeUnit.SECONDS);
        builder.writeTimeout(60, TimeUnit.SECONDS);
        builder.retryOnConnectionFailure(true);

        // =========================
        // DEBUG SSL HANDLE
        // =========================
        if (isDebug) {

            try {

                final TrustManager[] trustAllCerts = new TrustManager[]{
                        new X509TrustManager() {

                            @Override
                            public void checkClientTrusted(
                                    X509Certificate[] chain,
                                    String authType
                            ) throws CertificateException {
                            }

                            @Override
                            public void checkServerTrusted(
                                    X509Certificate[] chain,
                                    String authType
                            ) throws CertificateException {
                            }

                            @Override
                            public X509Certificate[] getAcceptedIssuers() {
                                return new X509Certificate[]{};
                            }
                        }
                };

                SSLContext sslContext =
                        SSLContext.getInstance("TLS");

                sslContext.init(
                        null,
                        trustAllCerts,
                        new SecureRandom()
                );

                SSLSocketFactory sslSocketFactory =
                        sslContext.getSocketFactory();

                builder.sslSocketFactory(
                        sslSocketFactory,
                        (X509TrustManager) trustAllCerts[0]
                );

                builder.hostnameVerifier(new HostnameVerifier() {
                    @Override
                    public boolean verify(
                            String hostname,
                            SSLSession session
                    ) {
                        return true;
                    }
                });

                Log.d(TAG, "Unsafe SSL enabled for DEBUG");

            } catch (Exception e) {
                Log.e(TAG, "SSL setup failed", e);
            }
        }

        return builder.build();
    }

    @Provides
    @Singleton
    public static Retrofit provideRetrofit(
            OkHttpClient client
    ) {

        return new Retrofit.Builder()
                .baseUrl(ApiConstants.BASE_URL)
                .client(client)
                .addConverterFactory(
                        ScalarsConverterFactory.create()
                )
                .addConverterFactory(
                        GsonConverterFactory.create()
                )
                .build();
    }

    @Provides
    @Singleton
    public static ApiService provideApiService(
            Retrofit retrofit
    ) {
        return retrofit.create(ApiService.class);
    }
}