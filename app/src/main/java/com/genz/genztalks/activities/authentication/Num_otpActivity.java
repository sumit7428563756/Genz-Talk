package com.genz.genztalks.activities.authentication;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.response.OtpResponse;
import com.genz.genztalks.model.response.Verify_otpResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class Num_otpActivity extends BaseActivity {

    private MainViewModel viewModel;
    private EditText phone, otp;
    private ProgressBar progressbar2;

    private TextView policyText;

    private MaterialButton submit, sendOtp;
    private LinearProgressIndicator otpLoader;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_num_otp);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        int surfaceColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        getWindow().setNavigationBarColor(surfaceColor);
        setStatusBar(surfaceColor);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }
        phone = findViewById(R.id.phone2);
        otp = findViewById(R.id.otp);
        submit = findViewById(R.id.submitbtn);
        sendOtp = findViewById(R.id.OtpBtn);
        progressbar2 = findViewById(R.id.Progressbar2);
        policyText = findViewById(R.id.policyText);
        otpLoader = findViewById(R.id.otpLoader);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        String fullText = "By continuing, you agree to App Privacy Policy & Terms & Conditions";

        SpannableString spannable = new SpannableString(fullText);

// Find positions dynamically
        String privacy = "Privacy Policy";
        String terms = "Terms & Conditions";

        int privacyStart = fullText.indexOf(privacy);
        int privacyEnd = privacyStart + privacy.length();

        int termsStart = fullText.indexOf(terms);
        int termsEnd = termsStart + terms.length();


        ClickableSpan privacyClick = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                openBrowser("https://futuretest.in/information/Privacy-Policy");
            }
        };


        ClickableSpan termsClick = new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                openBrowser("https://futuretest.in/information/Term-and-Condition");
            }
        };


        if (privacyStart != -1) {
            spannable.setSpan(privacyClick, privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        if (termsStart != -1) {
            spannable.setSpan(termsClick, termsStart, termsEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        policyText.setText(spannable);
        policyText.setMovementMethod(LinkMovementMethod.getInstance());
        policyText.setHighlightColor(Color.TRANSPARENT);

        sendOtp.setOnClickListener(v -> sendOtp());
        submit.setOnClickListener(v -> verifyOtp());
    }

    private void sendOtp() {
        String mobile = phone.getText().toString().trim();

        if (mobile.isEmpty()) {
            Toast.makeText(this, "Enter mobile number", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.otp(mobile).observe(this, resource -> {
            switch (resource.status) {

                case LOADING:
                    progressbar2.setVisibility(View.GONE);
                    otpLoader.setVisibility(View.VISIBLE);
                    sendOtp.setEnabled(false);
                    sendOtp.setText("Sending...");
                    break;

                case SUCCESS:
                    progressbar2.setVisibility(View.GONE);
                    otpLoader.setVisibility(View.GONE);
                    sendOtp.setEnabled(true);
                    sendOtp.setText("Send OTP");
                    Toast.makeText(this, "OTP sent successfully", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressbar2.setVisibility(View.GONE);
                    otpLoader.setVisibility(View.GONE);
                    sendOtp.setEnabled(true);
                    sendOtp.setText("Send OTP");
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void verifyOtp() {
        String mobile = phone.getText().toString().trim();
        String otpText = otp.getText().toString().trim();

        if (mobile.isEmpty() || otpText.isEmpty()) {
            Toast.makeText(this, "Enter mobile and OTP", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.verifyOtp(mobile, otpText).observe(this, new Observer<Resource<Verify_otpResponse>>() {
            @Override
            public void onChanged(Resource<Verify_otpResponse> resource) {

                switch (resource.status) {
                    case LOADING:
                        progressbar2.setVisibility(View.GONE);
                        otpLoader.setVisibility(View.VISIBLE);
                        submit.setEnabled(false);
                        submit.setText("Verifying...");
                        break;

                    case SUCCESS:
                        progressbar2.setVisibility(View.GONE);
                        otpLoader.setVisibility(View.GONE);
                        submit.setEnabled(true);
                        submit.setText("Continue");

                        String tempToken = resource.data.getTempToken();

                        SharedPref.getInstance(Num_otpActivity.this)
                                .saveTempToken(tempToken);

                        Intent intent = new Intent(Num_otpActivity.this, SignUpActivity.class);
                        intent.putExtra( "mobile",mobile);
                        startActivity(intent);
                        finish();

                        break;

                    case ERROR:
                        progressbar2.setVisibility(View.GONE);
                        otpLoader.setVisibility(View.GONE);
                        submit.setEnabled(true);
                        submit.setText("Continue");
                        Toast.makeText(Num_otpActivity.this, "Invalid OTP", Toast.LENGTH_SHORT).show();
                        break;
                }
            }
        });


    }


    private void openBrowser(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }
}
