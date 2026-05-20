package com.genz.genztalks.activities.creator;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.genz.genztalks.R;
import com.genz.genztalks.helper.BaseActivity;
import com.google.android.material.button.MaterialButton;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class creatorSplashActivity extends BaseActivity {

    private ImageView img, back;
    private MaterialButton next;
    private CheckBox box;
    private View mainContent;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable splashRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_creator_splash);
        setStatusBar(Color.BLACK);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }

        img = findViewById(R.id.img);
        back = findViewById(R.id.back2);
        mainContent = findViewById(R.id.mainContent);
        next = findViewById(R.id.next);
        box = findViewById(R.id.checkAgree);

        back.setOnClickListener(view -> onBackPressed());

        // Show splash image first
        img.setVisibility(View.VISIBLE);
        mainContent.setVisibility(View.GONE);

        // Runnable to hide splash after 3 seconds
        splashRunnable = () -> {
            img.setVisibility(View.GONE);
            mainContent.setVisibility(View.VISIBLE);
        };

        handler.postDelayed(splashRunnable, 3000);


        next.setEnabled(false);
        next.setAlpha(0.5f);

        // Enable button only if checkbox checked
        box.setOnCheckedChangeListener((buttonView, isChecked) -> {
            next.setEnabled(isChecked);
            next.setAlpha(isChecked ? 1f : 0.5f);
        });

        next.setOnClickListener(view -> {
            if (box.isChecked()) {
                Intent intent = new Intent(
                        creatorSplashActivity.this,
                        creatorActivity.class
                );
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Prevent memory leak
        if (splashRunnable != null) {
            handler.removeCallbacks(splashRunnable);
        }
    }
}