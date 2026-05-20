package com.genz.genztalks.activities.withdraw;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.R;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.request.BankRequest;
import com.genz.genztalks.model.response.BankDetailsResponse;
import com.genz.genztalks.network.MainViewModel;
import com.google.android.material.button.MaterialButton;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class bankActivity extends BaseActivity {

    private MaterialButton Save;
    private EditText edName, edAge, edIfsc, edBranch, edHolder, edUpi;

    private MainViewModel viewModel;

    private String card = String.valueOf(0);

    private ProgressBar progressBar;

    private CheckBox box;
    private ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_banking_details);
        back = findViewById(R.id.back2);
        edName = findViewById(R.id.edName);
        edAge = findViewById(R.id.edAge);
        edIfsc = findViewById(R.id.edIfsc);
        edBranch = findViewById(R.id.edBranch);
        edHolder = findViewById(R.id.edHolder);
        edUpi = findViewById(R.id.edUpi);
        box = findViewById(R.id.kycCheck);
        Save = findViewById(R.id.savebtn);
        progressBar = findViewById(R.id.progressBar5);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        back.setOnClickListener(v -> onBackPressed());

        Save.setOnClickListener(v -> saveBankDetails());


        getBankDetails();
    }


    private void saveBankDetails() {

        String bankName = edName.getText().toString().trim();
        String accountNumber = edAge.getText().toString().trim();
        String ifsc = edIfsc.getText().toString().trim();
        String branch = edBranch.getText().toString().trim();
        String holder = edHolder.getText().toString().trim();
        String upi = edUpi.getText().toString().trim();
        boolean kyc = box.isChecked();


        if (bankName.isEmpty()) {
            edName.setError("Enter bank name");
            edName.requestFocus();
            return;
        }

        if (accountNumber.isEmpty()) {
            edAge.setError("Enter account number");
            edAge.requestFocus();
            return;
        }

        if (accountNumber.length() < 9 || accountNumber.length() > 18) {
            edAge.setError("Invalid account number");
            edAge.requestFocus();
            return;
        }

        if (ifsc.isEmpty()) {
            edIfsc.setError("Enter IFSC code");
            edIfsc.requestFocus();
            return;
        }


        if (branch.isEmpty()) {
            edBranch.setError("Enter branch name");
            edBranch.requestFocus();
            return;
        }

        if (holder.isEmpty()) {
            edHolder.setError("Enter account holder name");
            edHolder.requestFocus();
            return;
        }


        if (upi.isEmpty() ) {
            edUpi.setError("Invalid UPI ID");
            edUpi.requestFocus();
            return;
        }

        if (!kyc) {
            Toast.makeText(this, "Please accept KYC consent", Toast.LENGTH_SHORT).show();
            return;
        }

        BankRequest request = new BankRequest(
                bankName,
                accountNumber,
                ifsc,
                branch,
                holder,
                card,
                upi,
                kyc
        );

        viewModel.saveBank(request).observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    if (response.data != null && response.data.isSuccess()) {
                        Toast.makeText(this, response.data.getMessage(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, WithdrawActivity.class));
                        finish();
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void getBankDetails() {

        viewModel.getBankDetails().observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    if (response.data != null && response.data.isSuccess()) {

                        BankDetailsResponse.BankDetails data = response.data.getBankDetails();

                        if (data != null) {


                            if (data.getBankName() != null)
                                edName.setText(data.getBankName());

                            if (data.getAccountNumber() != null)
                                edAge.setText(data.getAccountNumber());

                            if (data.getIfscCode() != null)
                                edIfsc.setText(data.getIfscCode());

                            if (data.getBranchName() != null)
                                edBranch.setText(data.getBranchName());

                            if (data.getAccountHolderName() != null)
                                edHolder.setText(data.getAccountHolderName());

                            if (data.getUpiId() != null)
                                edUpi.setText(data.getUpiId());


                            box.setChecked(true);
                        }
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
//                    Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


}
