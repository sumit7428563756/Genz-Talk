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
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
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
public class SignUpActivity extends BaseActivity {

    private RadioButton radioMale, radioFemale;
    private ProgressBar progressBar;

    private TextView policyText;

    private CheckBox box;
    private EditText etName, etUsername, etEmail, etMobile, etpassword;
    private MainViewModel viewModel;
    private MaterialButton signupButton;
    private LinearProgressIndicator signupLoader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        int surfaceColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(surfaceColor);
        getWindow().setNavigationBarColor(surfaceColor);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);
        progressBar = findViewById(R.id.progressBar);
        View signup = findViewById(R.id.signupbtn);
        policyText = findViewById(R.id.policyText);
        etName = findViewById(R.id.etName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etpassword = findViewById(R.id.etPassword);
        box = findViewById(R.id.checkAgree);
        signupButton = findViewById(R.id.signupbtn);
        signupLoader = findViewById(R.id.signupLoader);

        String mobile = getIntent().getStringExtra("mobile");
        if (mobile != null) {
            etMobile.setText(mobile);
        }


        viewModel = new ViewModelProvider(this).get(MainViewModel.class);


        String fullText = "By continuing, you agree to App Privacy Policy & Terms & Conditions";

        SpannableString spannable = new SpannableString(fullText);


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

        box.setOnCheckedChangeListener((buttonView, isChecked) -> {
            signup.setEnabled(isChecked);
            signup.setAlpha(isChecked ? 1f : 0.5f);
        });

        signup.setOnClickListener(view -> callSignupApi());

        radioMale.setOnClickListener(view -> {
            radioMale.setChecked(true);
            radioFemale.setChecked(false);
        });

        radioFemale.setOnClickListener(view -> {
            radioFemale.setChecked(true);
            radioMale.setChecked(false);
        });
    }


    private void callSignupApi() {

        if (!box.isChecked()) {
            Toast.makeText(this, "Please accept Terms & Conditions", Toast.LENGTH_SHORT).show();
            return;
        }
        String mobile = etMobile.getText().toString().trim();
        String fullName = etName.getText().toString().trim();
        String userName = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etpassword.getText().toString().trim();
        String gender = "";
        if (radioMale.isChecked()) gender = "male";
        else if (radioFemale.isChecked()) gender = "female";

        if (mobile.isEmpty() || fullName.isEmpty() || userName.isEmpty() || email.isEmpty() || password.isEmpty() || gender.isEmpty()) {
            Toast.makeText(this, "Enter All fields", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.signup(mobile, fullName, email, gender, password, userName)
                .observe(this, resource -> {
                    switch (resource.status) {
                        case LOADING:
                            progressBar.setVisibility(View.GONE);
                            signupLoader.setVisibility(View.VISIBLE);
                            signupButton.setEnabled(false);
                            signupButton.setText("Creating account...");
                            break;
                        case SUCCESS:
                            progressBar.setVisibility(View.GONE);
                            signupLoader.setVisibility(View.GONE);
                            signupButton.setEnabled(true);
                            signupButton.setText("Sign up");
                            if (resource.data != null && resource.data.getSuccess()) {
                                Toast.makeText(this, "Signup Successful!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
                                finish();
                            } else {
                                Toast.makeText(this, "Error: " + (resource.data != null ? resource.data.getMessage() : "Unknown"), Toast.LENGTH_SHORT).show();
                            }
                            break;
                        case ERROR:
                            progressBar.setVisibility(View.GONE);
                            signupLoader.setVisibility(View.GONE);
                            signupButton.setEnabled(true);
                            signupButton.setText("Sign up");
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
