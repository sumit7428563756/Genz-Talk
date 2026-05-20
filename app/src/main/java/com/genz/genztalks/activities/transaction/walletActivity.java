package com.genz.genztalks.activities.transaction;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.wallet.topUpActivity;
import com.genz.genztalks.activities.withdraw.WithdrawActivity;
import com.genz.genztalks.activities.withdraw.bankActivity;
import com.genz.genztalks.adapter.TransactionAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.BankDetailsResponse;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class walletActivity extends BaseActivity {

    private ImageView back;

    private MainViewModel viewModel;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;

    private SwipeRefreshLayout swipeRefresh;
    private MaterialCardView card, withdraw;

    private TextView coin, total, earning, tabAll, tabCredits, tabDebits;
    private LinearLayout emptyState;
    private ImageView toggleBalance;
    private TransactionAdapter adapter;
    private String originalBalanceText = "0";
    private boolean isBalanceVisible = true;

    private View transactionShimmer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_wallet);
        setStatusBar(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(getResources().getColor(R.color.wallet_page_bg));

        back = findViewById(R.id.back6);
        recyclerView = findViewById(R.id.Recycler);
        progressBar = findViewById(R.id.progress);
        card = findViewById(R.id.add);
        withdraw = findViewById(R.id.withDraw);
        toggleBalance = findViewById(R.id.toggleBalance);
        coin = findViewById(R.id.coin);
        total = findViewById(R.id.totalEarning);
        earning = findViewById(R.id.totalCoin);
        emptyState = findViewById(R.id.emptyState);
        tabAll = findViewById(R.id.tabAll);
        tabCredits = findViewById(R.id.tabCredits);
        tabDebits = findViewById(R.id.tabDebits);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        transactionShimmer = findViewById(R.id.shimmerLayout);

        back.setOnClickListener(v -> onBackPressed());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        card.setOnClickListener(view -> {
            Intent intent = new Intent(this, topUpActivity.class);
            startActivity(intent);
        });
        toggleBalance.setOnClickListener(v -> toggleBalanceVisibility());
        tabAll.setOnClickListener(v -> applyFilter(TransactionAdapter.FILTER_ALL));
        tabCredits.setOnClickListener(v -> applyFilter(TransactionAdapter.FILTER_CREDIT));
        tabDebits.setOnClickListener(v -> applyFilter(TransactionAdapter.FILTER_DEBIT));

        recyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        recyclerView.setHasFixedSize(true);
        adapter = new TransactionAdapter(this);
        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(() -> {
            refreshData();
        });

        loadTransactions();
        balance();
        getProfile();
        applyFilter(TransactionAdapter.FILTER_ALL);

        withdraw.setOnClickListener(v -> callBankAndNavigate());

    }

    private void refreshData() {
        loadTransactions();
        balance();
        getProfile();

        swipeRefresh.setRefreshing(false);
    }

    @Override
    protected void onResume() {
        super.onResume();

        refreshData();
    }



    private void startShimmer(View root) {

        List<View> views = getAllChildren(root);

        for (View v : views) {
            if (v instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) v).startShimmer();
            }
        }
    }


    private List<View> getAllChildren(View v) {
        List<View> result = new ArrayList<>();

        if (!(v instanceof ViewGroup)) {
            result.add(v);
            return result;
        }

        ViewGroup vg = (ViewGroup) v;

        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            result.addAll(getAllChildren(child));
        }

        return result;
    }

    private void stopShimmer(View root) {
        List<View> views = getAllChildren(root);

        for (View v : views) {
            if (v instanceof ShimmerFrameLayout) {
                ((ShimmerFrameLayout) v).stopShimmer();
            }
        }
    }


    private void showTransactionShimmer() {
        if (transactionShimmer.getVisibility() != View.VISIBLE) {
            transactionShimmer.setVisibility(View.VISIBLE);
            startShimmer(transactionShimmer);
        }
    }

    private void hideTransactionShimmer() {
        stopShimmer(transactionShimmer);
        transactionShimmer.setVisibility(View.GONE);
    }


    private void loadTransactions() {

        viewModel.transactions().observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                   showTransactionShimmer();
                    emptyState.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.GONE);
                    break;

                case SUCCESS:

                    hideTransactionShimmer();
                    swipeRefresh.setRefreshing(false);
                    if (response.data != null &&
                            response.data.getTransactionDatalist() != null) {

                        adapter.setList(response.data.getTransactionDatalist());
                        updateEmptyState();
                    } else {
                        adapter.setList(null);

                    }
                    updateEmptyState();

                    break;

                case ERROR:
                  hideTransactionShimmer();
                    swipeRefresh.setRefreshing(false);
                    updateEmptyState();
                    break;
            }
        });
    }


    private void callBankAndNavigate() {

        viewModel.getBankDetails().observe(this, response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    withdraw.setEnabled(false);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    withdraw.setEnabled(true);

                    startActivity(new Intent(this, WithdrawActivity.class));

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    withdraw.setEnabled(true);

                    if ("BANK_NOT_FOUND".equals(response.message)) {

                        startActivity(new Intent(this, bankActivity.class));

                    } else {
                        Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        });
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
                    swipeRefresh.setRefreshing(false);

                    if (response.data != null) {
                        originalBalanceText = response.data.getCoinBalance();
                        coin.setText(originalBalanceText);
                        earning.setText(response.data.getTotalEarning());
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    break;
            }

        });
    }


    private void getProfile() {
        userLoginData user = SharedPref.getInstance(this).getUser();
        int userId = user.getId();
        viewModel.getProfile(userId).observe(this, profileResponseResource -> {
            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    break;

                case SUCCESS:
                    ProfileResponse response = profileResponseResource.data;
                    swipeRefresh.setRefreshing(false);
                    if (response != null && response.getUserProfile() != null) {

                        profileData data = response.getUserProfile();


                        if (data.getIsFav() == 1) {

                            total.setVisibility(View.VISIBLE);
                            earning.setVisibility(View.VISIBLE);

                            withdraw.setVisibility(View.VISIBLE);


//                            withdraw.setOnClickListener(view -> {
//                                startActivity(new Intent(this, bankActivity.class));
//                            });

                        } else {
                            total.setVisibility(View.GONE);
                            earning.setVisibility(View.GONE);
                            withdraw.setVisibility(View.GONE);
                        }
                    }
                    break;


                case ERROR:
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void applyFilter(String filter) {
        adapter.applyFilter(filter);
        updateSelectedTab(filter);
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (adapter.getItemCount() == 0) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.INVISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void updateSelectedTab(String filter) {
        boolean isAll = TransactionAdapter.FILTER_ALL.equals(filter);
        boolean isCredit = TransactionAdapter.FILTER_CREDIT.equals(filter);
        boolean isDebit = TransactionAdapter.FILTER_DEBIT.equals(filter);

        styleTab(tabAll, isAll);
        styleTab(tabCredits, isCredit);
        styleTab(tabDebits, isDebit);
    }

    private void styleTab(TextView tab, boolean selected) {
        tab.setBackgroundResource(selected ? R.drawable.wallet_tab_selected_bg : android.R.color.transparent);
        tab.setTextColor(getResources().getColor(selected ? R.color.wallet_text_primary : R.color.wallet_text_secondary));
    }

    private void toggleBalanceVisibility() {
        isBalanceVisible = !isBalanceVisible;
        if (isBalanceVisible) {
            coin.setText(originalBalanceText);
            toggleBalance.setImageResource(android.R.drawable.ic_menu_view);
        } else {
            coin.setText("****");
            toggleBalance.setImageResource(android.R.drawable.ic_partial_secure);
        }
    }

}
