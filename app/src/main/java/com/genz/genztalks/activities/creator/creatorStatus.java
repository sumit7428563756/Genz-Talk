package com.genz.genztalks.activities.creator;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.response.favStatusResponse;
import com.genz.genztalks.network.MainViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class creatorStatus extends BaseActivity {

    private ProgressBar progressBar;
    private MainViewModel viewModel;

    private View dotPending, dotAccepted, dotRejected;

    private ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_creator_status);
        setStatusBar(Color.BLACK);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }

        progressBar = findViewById(R.id.Progressbar);
        back = findViewById(R.id.back6);

        dotPending = findViewById(R.id.dotPending);
        dotAccepted = findViewById(R.id.dotAccepted);
        dotRejected = findViewById(R.id.dotRejected);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        back.setOnClickListener(v -> {
            Intent intent = new Intent(creatorStatus.this, editActivity.class);
            startActivity(intent);
            finish();
        });



        getStatus();
    }


    private void getStatus() {

        viewModel.favStatus().observe(this, favStatusResource -> {

            if (favStatusResource == null) return;

            switch (favStatusResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    favStatusResponse response = favStatusResource.data;

                    if (response != null && response.getApplication() != null) {

                        String status = response.getApplication().getStatus();
                        updateUI(status);

                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, favStatusResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void updateUI(String status){

        if(status == null) return;

        status = status.trim().toLowerCase();

        if (status.equals("pending")) {

            dotPending.setBackgroundResource(R.drawable.circle_green);

            dotAccepted.setBackgroundResource(R.drawable.circle_gray);
            dotRejected.setBackgroundResource(R.drawable.circle_gray);

        }

        else if (status.equals("accept")) {

            dotPending.setBackgroundResource(R.drawable.circle_gray);
            dotAccepted.setBackgroundResource(R.drawable.circle_green);
            dotRejected.setBackgroundResource(R.drawable.circle_gray);

            startActivity(new Intent(creatorStatus.this, GtCreatorActivity.class));
            finish();
        }

        else if (status.equals("rejected")) {

            dotPending.setBackgroundResource(R.drawable.circle_gray);
            dotAccepted.setBackgroundResource(R.drawable.circle_gray);
            dotRejected.setBackgroundResource(R.drawable.circle_red);

        }

        else {

            dotPending.setBackgroundResource(R.drawable.circle_gray);
            dotAccepted.setBackgroundResource(R.drawable.circle_gray);
            dotRejected.setBackgroundResource(R.drawable.circle_gray);
        }
    }


}

