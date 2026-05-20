package com.genz.genztalks.utils.razorpay;

import android.app.Activity;
import android.widget.Toast;

import com.razorpay.Checkout;

import org.json.JSONObject;

public class RazorpayApi {

    public static void startPayment(Activity activity,
                                    String orderId,
                                    int amountInPaise,
                                    String email,
                                    String phone) {

        try {
            Checkout checkout = new Checkout();
            checkout.setKeyID(RazorpayConfig.KEY_ID);
            Checkout.preload(activity.getApplicationContext());

            JSONObject options = new JSONObject();
            options.put("name", "Genz talks");
            options.put("description", "Recharge Payment");
            options.put("order_id", orderId);
            options.put("currency", "INR");
            options.put("amount", amountInPaise);
            options.put("theme.color", "#6200EE");

            JSONObject prefill = new JSONObject();
            prefill.put("email", email);
            prefill.put("contact", phone);

            options.put("prefill", prefill);

            checkout.open(activity, options);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(activity, "Payment error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}