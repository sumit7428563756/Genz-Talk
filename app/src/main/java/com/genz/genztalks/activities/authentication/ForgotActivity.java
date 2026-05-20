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
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ForgotActivity extends BaseActivity {


    private MainViewModel viewModel;
    private EditText phone, Otp, enterPassword, confirmPassword;
    private ProgressBar progressbar3;
    private TextView policyText;


    private MaterialButton submit, sendOtp;
    private LinearProgressIndicator forgotLoader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_forgot);
        int surfaceColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(surfaceColor);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(surfaceColor);
//        WindowInsetsControllerCompat controller =
//                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
//        if (controller != null) {
//            controller.setAppearanceLightStatusBars(false);
//            controller.setAppearanceLightNavigationBars(false);
//        }
        submit = findViewById(R.id.submitbtn2);
        sendOtp = findViewById(R.id.Otpbtn2);
        progressbar3 = findViewById(R.id.Progressbar3);
        phone = findViewById(R.id.phone3);
        Otp = findViewById(R.id.otp2);
        enterPassword = findViewById(R.id.newPassword);
        policyText = findViewById(R.id.policyText);
        confirmPassword = findViewById(R.id.confirmPass);
        forgotLoader = findViewById(R.id.forgotLoader);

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

        submit.setOnClickListener(v -> forgot());


    }


    private void sendOtp() {
        String mobile = phone.getText().toString().trim();

        if (mobile.isEmpty()) {
            Toast.makeText(this, "Enter mobile number", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.forgot_otp(mobile).observe(this, resource -> {
            switch (resource.status) {

                case LOADING:
                    progressbar3.setVisibility(View.GONE);
                    forgotLoader.setVisibility(View.VISIBLE);
                    sendOtp.setEnabled(false);
                    sendOtp.setText("Sending...");
                    break;

                case SUCCESS:
                    progressbar3.setVisibility(View.GONE);
                    forgotLoader.setVisibility(View.GONE);
                    sendOtp.setEnabled(true);
                    sendOtp.setText("Send OTP");
                    Toast.makeText(this, "OTP sent successfully", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressbar3.setVisibility(View.GONE);
                    forgotLoader.setVisibility(View.GONE);
                    sendOtp.setEnabled(true);
                    sendOtp.setText("Send OTP");
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void forgot() {
        String mobile = phone.getText().toString().trim();
        String otp = Otp.getText().toString().trim();
        String newPassword = enterPassword.getText().toString().trim();
        String confirm = confirmPassword.getText().toString().trim();

        if (mobile.isEmpty() || otp.isEmpty() || newPassword.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Please Enter All Fields", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.forgot(mobile, otp, newPassword, confirm).observe(this, resource -> {
            switch (resource.status) {

                case LOADING:
                    progressbar3.setVisibility(View.GONE);
                    forgotLoader.setVisibility(View.VISIBLE);
                    submit.setEnabled(false);
                    submit.setText("Updating...");
                    break;

                case SUCCESS:
                    progressbar3.setVisibility(View.GONE);
                    forgotLoader.setVisibility(View.GONE);
                    submit.setEnabled(true);
                    submit.setText("Submit");
                    Intent intent = new Intent(ForgotActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                    Toast.makeText(this, "Password Changed Successfully", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressbar3.setVisibility(View.GONE);
                    forgotLoader.setVisibility(View.GONE);
                    submit.setEnabled(true);
                    submit.setText("Submit");
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void openBrowser(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }


}
