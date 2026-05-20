package com.genz.genztalks;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.genz.genztalks.activities.authentication.LoginActivity;
import com.genz.genztalks.activities.call.AudioCallActivity;
import com.genz.genztalks.activities.chat.ChatActivity;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.notification.NotificationActivity;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;
import com.genz.genztalks.utils.webtrc.CallStateManager;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private boolean isFromNotification = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        setContentView(R.layout.activity_main);
        getWindow().setStatusBarColor(getResources().getColor(android.R.color.black));
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);

        isFromNotification = handleIntent(getIntent());


//        CallStateManager state = CallStateManager.getInstance();
//        state.load(this);
//
//
//        boolean isCallScreenRunning = AudioCallActivity.isRunning;
//
//        if (state.isCallActive && !state.isCallEnded && !isCallScreenRunning) {
//            Intent intent = new Intent(this, AudioCallActivity.class);
//            intent.putExtra("USER_ID", Integer.parseInt(state.currentCallId));
//            intent.putExtra("IS_INCOMING", false);
//            startActivity(intent);
//            finish();
//            return;
//        }

        String token = SharedPref.getInstance(this).getToken();


        new Handler(Looper.getMainLooper()).postDelayed(() -> {


            if (handleIntent(getIntent())) {
                Log.d("MAIN_DEBUG", "Handled by notification, skip Home");
                return;
            }

            SharedPref sharedPref = SharedPref.getInstance(this);

            Intent intent;
            if (sharedPref.isLoggedIn()) {
                intent = new Intent(MainActivity.this, HomeActivity2.class);
            } else {
                intent = new Intent(MainActivity.this, LoginActivity.class);
            }

            Log.d("MAIN_DEBUG", "Opening default screen");

            startActivity(intent);
            finish();

        }, 3000);


    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }


    private boolean handleIntent(Intent intent) {

        Log.d("MAIN_DEBUG", "handleIntent called");

        if (intent == null) return false;

        Bundle extras = intent.getExtras();
        Log.d("MAIN_DEBUG", "Extras = " + extras);

        if (extras == null) return false;

        String type = extras.getString("type");
        Log.d("MAIN_DEBUG", "TYPE = " + type);

        if ("chat_message".equals(type) || "missed_call".equals(type)) {

            int userId = -1;

            if (extras.containsKey("receiverId")) {
                userId = extras.getInt("receiverId", -1);
            } else if (extras.containsKey("sender_id")) {
                try {
                    userId = Integer.parseInt(extras.getString("sender_id"));
                } catch (Exception e) {
                    Log.e("MAIN_DEBUG", "Invalid sender_id");
                }
            }

            Log.d("MAIN_DEBUG", "Opening ChatActivity → userId = " + userId);

            Intent homeIntent = new Intent(this, HomeActivity2.class);
            Intent chatIntent = new Intent(this, ChatActivity.class);

            chatIntent.putExtra("receiverId", userId);

            if (extras.containsKey("sender_name")) {
                chatIntent.putExtra("sender_name", extras.getString("sender_name"));
            }

//            chatIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivities(new Intent[]{homeIntent, chatIntent});
            finish();
            return true;
        }


        if ("waitlist_available".equals(type)) {

            Log.d("MAIN_DEBUG", "Opening GtFragment via HomeActivity2");

            Intent intents = new Intent(this, HomeActivity2.class);
            intents.putExtra("open_gt", true);
            intents.putExtras(extras);


//            intents.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intents);
            finish();
            return true;
        }

        if (type != null) {

            Log.d("MAIN_DEBUG", "Opening NotificationActivity for TYPE = " + type);

            Intent homeIntent = new Intent(this, HomeActivity2.class);

            Intent notiIntent = new Intent(this, NotificationActivity.class);
            notiIntent.putExtras(extras);

//            notiIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivities(new Intent[]{homeIntent, notiIntent});
            finish();
            return true;
        }

        Log.d("MAIN_DEBUG", "No matching extras");
        return false;
    }
}