package com.genz.genztalks.activities.wallet;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.adapter.BundleAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.bundlesData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.razorpay.PaymentActivity;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class topUpActivity extends BaseActivity {


    private ImageView back,wallet;

    private RecyclerView recyclerView;

    private ProgressBar progressBar;

    private TextView coins;

    private EditText custom;

    private bundlesData selectedBundle = null;

    private MainViewModel viewModel;

    private BundleAdapter adapter;

    private MaterialButton recharge;
    private List<bundlesData> bundleList = new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallet);
        setStatusBar(Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
        back = findViewById(R.id.back6);
        recyclerView = findViewById(R.id.notiRecycler);
        progressBar = findViewById(R.id.progress);
        coins = findViewById(R.id.coin);
        wallet = findViewById(R.id.wallet);
        recharge = findViewById(R.id.recharge);
        custom = findViewById(R.id.custom);

        back.setOnClickListener(v -> onBackPressed());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        recyclerView.setLayoutManager(new GridLayoutManager(this,3));
        adapter = new BundleAdapter(this, bundleList, bundle -> {

            userLoginData user = SharedPref.getInstance(this).getUser();
            int myId = user.getId();

            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra("userId", String.valueOf(myId));
            intent.putExtra("amount", bundle.getPrice());

            intent.putExtra("packageId", bundle.getId());
            intent.putExtra("duration", "");

            startActivity(intent);

        });

        recyclerView.setAdapter(adapter);

        recharge.setOnClickListener(v -> {

            String customAmount = custom.getText().toString().trim();

            if (selectedBundle == null && customAmount.isEmpty()) {
                Toast.makeText(this, "Select a bundle or enter amount", Toast.LENGTH_SHORT).show();
                return;
            }

            String amount;
            String packageId = "";
            String duration = "";

            if (!customAmount.isEmpty()) {

                try {
                    int amt = Integer.parseInt(customAmount);


                    if (amt <= 100) {
                        custom.setError("Minimum amount ₹100");
                        return;
                    }

                } catch (NumberFormatException e) {
                    custom.setError("Invalid input");
                    return;
                }

                amount = customAmount;
                packageId = "custom";
                duration = "custom";

            } else {
                amount = selectedBundle.getPrice();
                packageId = String.valueOf(selectedBundle.getId());
                duration = "";
            }

            userLoginData user = SharedPref.getInstance(this).getUser();
            int myId = user.getId();

            Intent intent = new Intent(this, PaymentActivity.class);
            intent.putExtra("userId", String.valueOf(myId));
            intent.putExtra("amount", amount);
            intent.putExtra("packageId", packageId);
            intent.putExtra("duration", duration);

            startActivity(intent);
        });


        custom.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() > 0) {
                    try {
                        int amount = Integer.parseInt(s.toString());

                        if (amount > 100) {
                            selectedBundle = null;
                            custom.setError(null);
                        } else {
                            selectedBundle = null;
                            custom.setError("Minimum amount ₹100");
                        }

                    } catch (NumberFormatException e) {
                        custom.setError("Invalid input");
                    }
                } else {
                    custom.setError(null);
                }
            }

            @Override public void afterTextChanged(Editable s) {}
        });

     balance();
     bundles();
    }

    @Override
    protected void onResume() {
        super.onResume();
        balance();

    }

    private void balance(){

        viewModel.balance().observe(this,response -> {

            if(response == null) return;

            switch (response.status){

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if(response.data != null){
                        coins.setText(String.valueOf(response.data.getCoinBalance()));
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    break;
            }

        });
    }


    private void bundles(){

        viewModel.bundles().observe(this,response -> {

            if(response == null) return;

            switch (response.status){

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (response.data != null && response.data.getBundles() != null) {

                        bundleList.clear();
                        bundleList.addAll(response.data.getBundles());
                        adapter.notifyDataSetChanged();

                    }


                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    break;
            }

        });
    }
}
