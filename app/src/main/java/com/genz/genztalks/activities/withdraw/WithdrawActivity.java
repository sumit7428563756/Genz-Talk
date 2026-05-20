package com.genz.genztalks.activities.withdraw;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.transaction.walletActivity;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class WithdrawActivity extends BaseActivity {


    private MainViewModel viewModel;

    private ProgressBar progressBar;

    private EditText etAmount;

    private TextView balance;

    private ImageView back;

    private MaterialButton btnWithdraw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_withdraw);
        etAmount = findViewById(R.id.etAmount);
        balance = findViewById(R.id.balance);
        back  = findViewById(R.id.back);
        btnWithdraw = findViewById(R.id.btnWithdraw );
        progressBar = findViewById(R.id.progressBar5);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        back.setOnClickListener(v -> onBackPressed());


        btnWithdraw.setOnClickListener(v -> {

            String amountStr = etAmount.getText().toString().trim();

            if (amountStr.isEmpty()) {
                etAmount.setError("Enter amount");
                return;
            }

            int amount = Integer.parseInt(amountStr);

            if (amount <= 0) {
                etAmount.setError("Invalid amount");
                return;
            }

            withdrawAmount(amount);
        });

        balance();

    }



    private void balance() {

        viewModel.balance().observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (response.data != null) {
                        String coinBalance = response.data.getCoinBalance();

                        balance.setText("Available balance 🪙 " + coinBalance);
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    break;
            }

        });
    }

    private void withdrawAmount(int amount) {

        viewModel.withdraw(amount).observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    btnWithdraw.setEnabled(false);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    if (response.data != null && response.data.isSuccess()) {
                        Toast.makeText(this, response.data.getMessage(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, walletActivity.class));
                        finish();
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    btnWithdraw.setEnabled(true);
                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }
}
