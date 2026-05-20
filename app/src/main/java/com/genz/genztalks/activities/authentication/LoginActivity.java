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
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class LoginActivity extends BaseActivity {


    private ProgressBar progressbar;
    private String serialNo = "";

    private EditText etPhone, etPassword;

    private TextView policyText;

    private MainViewModel viewModel;
    private MaterialButton loginButton;
    private LinearProgressIndicator loginLoader;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.acitvity_login);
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
        View loginBtn = findViewById(R.id.loginbtn);
        View forgotBtn = findViewById(R.id.forgetbtn);
        View signupBtn = findViewById(R.id.signbtn);
//        View googleBtn = findViewById(R.id.googleBtn);
//        View appleBtn = findViewById(R.id.appleBtn);
        progressbar = findViewById(R.id.Progressbar);
        etPhone = findViewById(R.id.etPhone);
        policyText = findViewById(R.id.policyText);
        etPassword = findViewById(R.id.etPassword);
        loginButton = findViewById(R.id.loginbtn);
        loginLoader = findViewById(R.id.loginLoader);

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


        loginBtn.setOnClickListener(view -> loginApi());

        // Forgot Password
        forgotBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotActivity.class));
        });

        // Sign
        signupBtn.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, Num_otpActivity.class));
        });

//        View.OnClickListener comingSoonClick = v ->
//                Toast.makeText(
//                        LoginActivity.this,
//                        "Please click on Sign Up. These options will be available soon 🙂",
//                        Toast.LENGTH_SHORT
//                ).show();
//
//        googleBtn.setOnClickListener(comingSoonClick);
//        appleBtn.setOnClickListener(comingSoonClick);


    }


    private void loginApi() {
        String mobile = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        viewModel.login(mobile, password).observe(this, resource -> {
            switch (resource.status) {
                case LOADING:
                    progressbar.setVisibility(View.GONE);
                    loginLoader.setVisibility(View.VISIBLE);
                    loginButton.setEnabled(false);
                    loginButton.setText("Syncing vibes...");
                    break;
                case SUCCESS:
                    progressbar.setVisibility(View.GONE);
                    loginLoader.setVisibility(View.GONE);
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                    if (resource.data != null && resource.data.getSuccess()) {

                        String Token = resource.data.getToken();
                        userLoginData user = resource.data.getUserLogin();

                        SharedPref.getInstance(LoginActivity.this).saveLoginData(Token, user);

                        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity2.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Error: " + (resource.data != null ? resource.data.getMessage() : "Unknown"), Toast.LENGTH_SHORT).show();
                    }
                    break;
                case ERROR:
                    progressbar.setVisibility(View.GONE);
                    loginLoader.setVisibility(View.GONE);
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                    Toast.makeText(this, "Error: " + resource.message, Toast.LENGTH_SHORT).show();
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
