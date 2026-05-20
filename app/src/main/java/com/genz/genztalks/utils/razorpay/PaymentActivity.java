package com.genz.genztalks.utils.razorpay;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.ComponentActivity;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.genz.genztalks.model.request.RechargeRequest;
import com.genz.genztalks.model.response.CreateOrderResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.razorpay.PaymentResultListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PaymentActivity extends ComponentActivity implements PaymentResultListener {

    private MainViewModel viewModel;

    private String userId = "";
    private String packageId = "";
    private String duration = "";
    private String price = "";
    private String backendOrderId = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        readIntentData(getIntent());

        // Validation
        if (userId.isEmpty() || price.isEmpty()) {
            Toast.makeText(this, "Missing payment data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        final String emailFinal = getIntent().getStringExtra("email") != null
                ? getIntent().getStringExtra("email")
                : "test@example.com";

        final String phoneFinal = getIntent().getStringExtra("phone") != null
                ? getIntent().getStringExtra("phone")
                : "9999999999";

        final int amountInPaise = (int) (Double.parseDouble(price) * 100);

        viewModel.createOrder(price, RazorpayConfig.KEY_ID, RazorpayConfig.KEY_SECRET)
                .observe(this, state -> {

                    if (state.status == Resource.Status.SUCCESS && state.data != null) {

                        CreateOrderResponse data = state.data;

                        backendOrderId = data.getOrderId();

                        RazorpayApi.startPayment(
                                PaymentActivity.this,
                                backendOrderId,
                                amountInPaise,
                                emailFinal,
                                phoneFinal
                        );

                    } else if (state.status == Resource.Status.ERROR) {

                        Toast.makeText(
                                PaymentActivity.this,
                                "Order creation failed: " + state.message,
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();
                    }
                });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null) readIntentData(intent);
    }

    private void readIntentData(Intent intent) {
        userId = intent.getStringExtra("userId");
        packageId = intent.getStringExtra("packageId");
        duration = intent.getStringExtra("duration");
        price = intent.getStringExtra("amount");

        if (userId == null) userId = "";
        if (packageId == null) packageId = "";
        if (duration == null) duration = "";
        if (price == null) price = "";

        Log.d("PaymentActivity", "userId=" + userId);
        Log.d("PaymentActivity", "packageId=" + packageId);
        Log.d("PaymentActivity", "duration=" + duration);
        Log.d("PaymentActivity", "price=" + price);
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentId) {

        Toast.makeText(this, "Payment Successful", Toast.LENGTH_LONG).show();

        if (razorpayPaymentId != null && !userId.isEmpty()) {

            String createdAt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(new Date());

            Log.d("PaymentActivity", "PaymentId=" + razorpayPaymentId);

            RechargeRequest.Data data = new RechargeRequest.Data(
                    "Recharge",
                    "add",
                    userId,
                    duration,
                    price,
                    packageId,
                    createdAt,
                    backendOrderId
            );

            RechargeRequest request = new RechargeRequest(
                    "success",
                    "Recharge successfully",
                    data
            );

            viewModel.rechargeWallet(request).observe(this, response -> {

                if (response.status == Resource.Status.SUCCESS) {

                    Toast.makeText(
                            PaymentActivity.this,
                            "Wallet Recharge Successful",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();

                } else if (response.status == Resource.Status.ERROR) {

                    Toast.makeText(
                            PaymentActivity.this,
                            "Recharge failed: " + response.message,
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                }
            });

        } else {
            Toast.makeText(this, "Missing data for update.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public void onPaymentError(int code, String response) {
        Toast.makeText(this, "Payment Failed", Toast.LENGTH_LONG).show();
        finish();
    }
}