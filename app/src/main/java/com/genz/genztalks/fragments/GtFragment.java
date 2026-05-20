package com.genz.genztalks.fragments;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.block.BlockedActivity;
import com.genz.genztalks.activities.creator.GtCreatorActivity;
import com.genz.genztalks.activities.creator.creatorSplashActivity;
import com.genz.genztalks.activities.creator.creatorStatus;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.activities.followers.followerActivity;
import com.genz.genztalks.activities.following.followingActivity;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.membership.membershipActivity;
import com.genz.genztalks.activities.post.SavePostActivity;
import com.genz.genztalks.activities.setting.SettingActivity;
import com.genz.genztalks.activities.transaction.walletActivity;
import com.genz.genztalks.activities.waitlist.waitlistActivity;
import com.genz.genztalks.adapter.CreatorAdapter;
import com.genz.genztalks.adapter.WaitlistAdapter;
import com.genz.genztalks.model.data.creatorData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;


@AndroidEntryPoint
public class GtFragment extends Fragment {

    private ImageView dots;
    private RecyclerView recyclerView;
    private CreatorAdapter adapter;
    private MainViewModel viewModel;
    private TextView coin;

    private int myId;

    private boolean isSwitchingMode = false;

    private boolean shouldShowSwitchFab = false;

    private int isFav = 0;

    private int waitlistCount = 0;

    private String favStatus = null;
    private SwipeRefreshLayout swipeRefresh;
    private LinearLayout emptyCreatorsState;
    private LinearLayout emptyWaitlistState;
    private TextView headerTitle;
    private TextView headerSubtitle;
    private CardView switchFabContainer;
    private SwitchMaterial availabilitySwitch;
    private ProgressBar progressBar;

    private LinearLayout walletPill;

    private boolean isOnlineMode = false;
    private boolean isWaitlistMode = false;
    private WaitlistAdapter waitlistAdapter;
    private TextInputEditText searchInput;
    private MaterialCardView searchCard;
    private GridLayoutManager creatorsLayoutManager;
    private RecyclerView.ItemDecoration gridDecoration;

    private View waitlistShimmer,creatorShimmer;

     private int currentBalance = 0;
    private boolean unreadObserverBound = false;

    public GtFragment() {
        super(R.layout.acitivity_gt);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        progressBar = view.findViewById(R.id.homeProgress);
        recyclerView = view.findViewById(R.id.notiRecycler);
        coin = view.findViewById(R.id.coin);
        dots = view.findViewById(R.id.dots);
        availabilitySwitch = view.findViewById(R.id.availabilitySwitch);
        switchFabContainer = view.findViewById(R.id.switchFabContainer);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        emptyCreatorsState = view.findViewById(R.id.emptyCreatorsState);
        emptyWaitlistState = view.findViewById(R.id.emptyWaitlistState);
        headerTitle = view.findViewById(R.id.txtSeach);
        headerSubtitle = view.findViewById(R.id.subTitle);
        walletPill = view.findViewById(R.id.walletPill);
        searchInput = view.findViewById(R.id.searchInput);
        searchCard = view.findViewById(R.id.searchCard);
        waitlistShimmer = view.findViewById(R.id.waitlistShimmer);
        creatorShimmer = view.findViewById(R.id.creatorShimmer);
        dots.setOnClickListener(v -> showBottomSheet());

        walletPill.setOnClickListener(v -> startActivity(new Intent(getContext(), walletActivity.class)));

        adapter = new CreatorAdapter(
                requireContext(),
                viewModel,
                query -> searchCreators(query),
                currentBalance
        );



        creatorsLayoutManager = new GridLayoutManager(requireContext(), 2);

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchCreators(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        creatorsLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return 1; // no header now
            }
        });

        gridDecoration = new GridSpacingItemDecoration(2, 0, true);
        recyclerView.setLayoutManager(creatorsLayoutManager);
        recyclerView.addItemDecoration(gridDecoration);
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);

        getProfile();

        swipeRefresh.setOnRefreshListener(() -> {

            getProfile();
            balance();
        });
        observeUnreadCounts();
//        setupKeyboardListener(view);

    }

    @Override
    public void onResume() {
        super.onResume();

        balance();
//        getProfile();
    }


    private void observeUnreadCounts() {
        if (unreadObserverBound) return;
        unreadObserverBound = true;

        viewModel.getUnreadCounts().observe(getViewLifecycleOwner(), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    break;

                case SUCCESS:

                    int chatCount = 0;
                    int notificationCount = 0;


                    if (resource.data != null) {

                        chatCount = resource.data.getUnreadChatMessages();
                        notificationCount = resource.data.getUnreadNotifications();
                        waitlistCount = resource.data.getUnreadWaitlist();

                    }

                    ((HomeActivity2) requireActivity()).showChatBadge(chatCount);


                    break;

                case ERROR:
                    Log.e("UNREAD_DEBUG", "Error: " + resource.message);
                    break;
            }
        });
    }

//    private void setupKeyboardListener(View root) {
//
//        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
//
//            Rect r = new Rect();
//            root.getWindowVisibleDisplayFrame(r);
//
//            int screenHeight = root.getRootView().getHeight();
//            int keypadHeight = screenHeight - r.bottom;
//
//            boolean isKeyboardOpen = keypadHeight > screenHeight * 0.15;
//
//            View switchFab = root.findViewById(R.id.switchFabContainer);
//
//            if (switchFab != null) {
//                if (isKeyboardOpen) {
//                    switchFab.setVisibility(View.GONE);
//                } else {
//                    switchFab.setVisibility(View.VISIBLE);
//                }
//            }
//        });
//    }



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



    public void showBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_layout5, null);
        dialog.setContentView(view);

        TextView textWallet = view.findViewById(R.id.Wallet);
        TextView gt = view.findViewById(R.id.textGt);
        TextView waitlist = view.findViewById(R.id.textWaitlist);
        TextView badge = view.findViewById(R.id.waitlistBadge);

        TextView textMembership = view.findViewById(R.id.textMembership);
        ImageView iconMembership = view.findViewById(R.id.iconMembership);

        FrameLayout lytWaitlist = view.findViewById(R.id.waitList);
        FrameLayout lytMembership = view.findViewById(R.id.membership);
        ImageView  iconWaitlist  = view.findViewById(R.id.iconWaitlist);

        View clickWallet = view.findViewById(R.id.clickWallet);
        View clickGt = view.findViewById(R.id.clickGt);
        View clickWaitlist = view.findViewById(R.id.clickWaitList);
        View clickMembership = view.findViewById(R.id.clickMembership);



        if (isFav == 1) {

            // Show Waitlist
            lytWaitlist.setVisibility(View.VISIBLE);
            iconWaitlist.setVisibility(View.VISIBLE);
            waitlist.setVisibility(View.VISIBLE);
            clickWaitlist.setVisibility(View.VISIBLE);
            textMembership.setVisibility(View.VISIBLE);
            iconMembership.setVisibility(View.VISIBLE);
            // Show Membership
            clickMembership.setVisibility(View.VISIBLE);
            lytMembership.setVisibility(View.VISIBLE);

            // Hide GT
            clickGt.setVisibility(View.GONE);

            // Badge logic
            if (waitlistCount > 0) {
                badge.setVisibility(View.VISIBLE);
                badge.setText(waitlistCount > 99 ? "99+" : String.valueOf(waitlistCount));
            } else {
                badge.setVisibility(View.GONE);
            }

        } else {

            // Hide Waitlist
            lytWaitlist.setVisibility(View.GONE);
            clickWaitlist.setVisibility(View.GONE);

            // Hide Membership
            clickMembership.setVisibility(View.GONE);

            // Show GT
            clickGt.setVisibility(View.VISIBLE);
        }


        View.OnClickListener walletClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), walletActivity.class));
        };
        textWallet.setOnClickListener(walletClick);
        clickWallet.setOnClickListener(walletClick);


        View.OnClickListener waitlistClick = v -> {
            dialog.dismiss();

            if (isFav == 1) {
                startActivity(new Intent(getContext(), waitlistActivity.class));
            }
        };

        waitlist.setOnClickListener(waitlistClick);
        clickWaitlist.setOnClickListener(waitlistClick);

        View.OnClickListener membershipClick = v -> {
            dialog.dismiss();

            if (isFav == 1) {
                startActivity(new Intent(getContext(), membershipActivity.class));
            }
        };
        textMembership.setOnClickListener(membershipClick );
        clickMembership.setOnClickListener(membershipClick );


        View.OnClickListener gtClick = v -> {

            dialog.dismiss();

            Intent intent;

            if (isFav == 0 && favStatus == null) {

                intent = new Intent(getContext(), creatorSplashActivity.class);

            } else if (isFav == 0 && "pending".equalsIgnoreCase(favStatus)) {

                intent = new Intent(getContext(), creatorStatus.class);

            } else if (isFav == 1 && "pending".equalsIgnoreCase(favStatus)) {

                intent = new Intent(getContext(), creatorStatus.class);

            } else if (isFav == 1 && "accepted".equalsIgnoreCase(favStatus)) {

                intent = new Intent(getContext(), GtCreatorActivity.class);

            } else if (isFav == 0 && "rejected".equalsIgnoreCase(favStatus)) {

                intent = new Intent(getContext(), creatorStatus.class);

            } else {

                intent = new Intent(getContext(), creatorSplashActivity.class);
            }

            startActivity(intent);
        };
        gt.setOnClickListener(gtClick);
        clickGt.setOnClickListener(gtClick);


        dialog.show();
    }

    private void balance() {

        observeResourceOnce(viewModel.balance(), response -> {

            if (response == null) return;

            switch (response.status) {

                case LOADING:
                    break;

                case SUCCESS:
                    if (response.data != null) {
                        currentBalance = (int) Double.parseDouble(response.data.getCoinBalance());
                        coin.setText(String.valueOf(response.data.getCoinBalance()));
                        adapter.setCurrentBalance(currentBalance);

                    }
                    break;

                case ERROR:
                    break;
            }
        });
    }

    public void getCreators() {

        enterCreatorsMode();

        hideWaitlistShimmer();

        resetAllShimmers();

        boolean isRefreshing = swipeRefresh.isRefreshing();

        if (!isRefreshing) {
            showCreatorShimmer();
        }

        observeResourceOnce(viewModel.getCreator(20, 0), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    if (!isRefreshing) {
                        showCreatorShimmer();
                    }
                    updateEmptyState(true, false);
                    break;

                case SUCCESS:
                    hideCreatorShimmer();
                    swipeRefresh.setRefreshing(false);


                    if (resource.data != null &&
                            resource.data.getCreatorData() != null) {

                        ArrayList<creatorData> list = new ArrayList<>();

                        for (creatorData creator : resource.data.getCreatorData()) {

                            if (creator.getId() != myId) {
                                list.add(creator);
                            }
                        }

                        preloadCreatorAvatars(list);
                        adapter.setData(list);
                        updateEmptyState(false, list.isEmpty());
                    } else {
                        adapter.setData(new ArrayList<>());
                        updateEmptyState(false, true);
                    }
                    break;

                case ERROR:
                    hideCreatorShimmer();
                    swipeRefresh.setRefreshing(false);

                    Toast.makeText(requireContext(),
                            resource.message,
                            Toast.LENGTH_SHORT).show();
                    updateEmptyState(false, adapter.getItemCount() <= 1);
                    break;
            }
        });
    }



    public class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {

        private int spanCount;
        private int spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(Rect outRect, View view,
                                   RecyclerView parent, RecyclerView.State state) {

            int position = parent.getChildAdapterPosition(view);



            int column = (position - 1) % spanCount;

            outRect.left = column == 0 ? 12 : 6;
            outRect.right = column == 0 ? 6 : 12;
            outRect.bottom = 12;

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount;
                outRect.right = (column + 1) * spacing / spanCount;

                if (position > spanCount) {
                    outRect.top = spacing;
                }
            } else {
                outRect.left = column * spacing / spanCount;
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) {
                    outRect.top = spacing;
                }
            }
        }
    }

    public void searchCreators(String query) {


        if (isSwitchingMode) return;

        if (query == null || query.trim().isEmpty()) {
//            getCreators();
            if (!isWaitlistMode) {
                getCreators();
            }

            return;
        }

        boolean isRefreshing = swipeRefresh.isRefreshing();

        if (!isRefreshing) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }

        observeResourceOnce(viewModel.favSearch(query, 20), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    if (!isRefreshing) {
                        progressBar.setVisibility(View.VISIBLE);
                    }
                    recyclerView.setVisibility(View.GONE);
                    updateEmptyState(true, false);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    recyclerView.setVisibility(View.VISIBLE);

                    if (resource.data != null &&
                            resource.data.getFavSearchData() != null) {

                        adapter.setSearchData(resource.data.getFavSearchData());
                        updateEmptyState(false, resource.data.getFavSearchData().isEmpty());
                    } else {
                        adapter.setSearchData(new ArrayList<>());
                        updateEmptyState(false, true);
                    }
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    recyclerView.setVisibility(View.VISIBLE);

                    Toast.makeText(requireContext(),
                            resource.message,
                            Toast.LENGTH_SHORT).show();
                    updateEmptyState(false, adapter.getItemCount() <= 1);
                    break;
            }
        });
    }

    private void updateEmptyState(boolean loading, boolean empty) {
        if (loading) {
            emptyCreatorsState.setVisibility(View.GONE);
            if (emptyWaitlistState != null) emptyWaitlistState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
            return;
        }

        if (isWaitlistMode) {
            emptyCreatorsState.setVisibility(View.GONE);
            if (empty) {
                if (emptyWaitlistState != null) emptyWaitlistState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                if (emptyWaitlistState != null) emptyWaitlistState.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
            return;
        }

        if (emptyWaitlistState != null) emptyWaitlistState.setVisibility(View.GONE);
        if (empty) {
            emptyCreatorsState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.VISIBLE);
        } else {
            emptyCreatorsState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void enterWaitlistMode() {

        isWaitlistMode = true;


        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));


        if (gridDecoration != null) {
            recyclerView.removeItemDecoration(gridDecoration);
        }


        recyclerView.setPadding(0,
                recyclerView.getPaddingTop(),
                0,
                recyclerView.getPaddingBottom());

        recyclerView.setClipToPadding(false);

        if (headerTitle != null) headerTitle.setText("Your Waitlist");
        if (headerSubtitle != null) headerSubtitle.setText("People waiting to talk to you");
    }

    private void enterCreatorsMode() {
        if (isWaitlistMode) {
            isWaitlistMode = false;

            recyclerView.setLayoutManager(creatorsLayoutManager);
            if (gridDecoration != null) {
                recyclerView.removeItemDecoration(gridDecoration);
                recyclerView.addItemDecoration(gridDecoration);
            }
            int sidePad = (int) (8 * getResources().getDisplayMetrics().density);
            recyclerView.setPadding(sidePad,
                    recyclerView.getPaddingTop(),
                    sidePad,
                    recyclerView.getPaddingBottom());
            recyclerView.setAdapter(adapter);
        }

        if (headerTitle != null) headerTitle.setText("GT Creators");
        if (headerSubtitle != null) headerSubtitle.setText("Discover trending creators");
    }

    private void loadWaitlist() {

        enterWaitlistMode();
        hideCreatorShimmer();


//        recyclerView.setAdapter(null);
//        recyclerView.setVisibility(View.GONE);
//        waitlistShimmer.setVisibility(View.VISIBLE);
//        startShimmer(waitlistShimmer);

        resetAllShimmers();

        boolean isRefreshing = swipeRefresh.isRefreshing();

        if (!isRefreshing) {
            showWaitlistShimmer();
        }
//        recyclerView.setVisibility(View.GONE);
        if (emptyWaitlistState != null) emptyWaitlistState.setVisibility(View.GONE);

//        viewModel.getWaitlist().observe(getViewLifecycleOwner(), resource -> {

        observeResourceOnce(viewModel.getWaitlist(), resource -> {

            if (resource == null) return;

            switch (resource.status) {

//                case LOADING:
//                    recyclerView.setVisibility(View.GONE);
//                    waitlistShimmer.setVisibility(View.VISIBLE);
//                    break;


                case LOADING:
                    if (!isRefreshing) {
                        showWaitlistShimmer();
                    }
                    break;

                case SUCCESS:
                    hideWaitlistShimmer();
                    swipeRefresh.setRefreshing(false);

                    java.util.List<com.genz.genztalks.model.response.getWaitlistResponse.WaitlistItem> items =
                            (resource.data != null) ? resource.data.getWaitlist() : null;

                    if (items == null) items = new java.util.ArrayList<>();

                    waitlistAdapter = new WaitlistAdapter(items);
                    recyclerView.setAdapter(waitlistAdapter);

                    waitlistAdapter.setOnCardClickListner(userId -> {
                        callWaitlistNotify(userId);
                    });

                    updateEmptyState(false, items.isEmpty());

                    break;

                case ERROR:

                    hideWaitlistShimmer();
                    swipeRefresh.setRefreshing(false);

                    Toast.makeText(requireContext(),
                            resource.message,
                            Toast.LENGTH_SHORT).show();

                    updateEmptyState(false,
                            waitlistAdapter == null || waitlistAdapter.getItemCount() == 0);

                    break;
            }
        });
    }


    private void resetAllShimmers() {
        stopShimmer(waitlistShimmer);
        stopShimmer(creatorShimmer);

        waitlistShimmer.setVisibility(View.GONE);
        creatorShimmer.setVisibility(View.GONE);
    }

    private void showCreatorShimmer() {

        hideWaitlistShimmer();
        recyclerView.setVisibility(View.GONE);
        creatorShimmer.setVisibility(View.VISIBLE);
        startShimmer(creatorShimmer);
    }

    private void hideCreatorShimmer() {
        stopShimmer(creatorShimmer);
        creatorShimmer.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }



    private void showWaitlistShimmer() {
        hideCreatorShimmer();
        recyclerView.setVisibility(View.GONE);
        waitlistShimmer.setVisibility(View.VISIBLE);
        startShimmer(waitlistShimmer);
    }

    private void hideWaitlistShimmer() {
        stopShimmer(waitlistShimmer);
        waitlistShimmer.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }


    private void callWaitlistNotify(int userId) {

        viewModel.waitlistNotify(userId).observe(getViewLifecycleOwner(), resource -> {

            switch (resource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if (resource.data != null) {

                        Toast.makeText(requireContext(),
                                resource.data.getMessage(),
                                Toast.LENGTH_SHORT).show();

                        if (waitlistAdapter != null) {
                            waitlistAdapter.removeItemByUserId(userId);
                            updateEmptyState(false, waitlistAdapter.getItemCount() == 0);
                        }
                    }

                    break;

                case ERROR:

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(requireContext(),
                            resource.message,
                            Toast.LENGTH_SHORT).show();

                    break;
            }
        });
    }



    private void getProfile() {

        userLoginData user = SharedPref.getInstance(requireContext()).getUser();

        if (user == null) return;

        int userId = user.getId();

        observeResourceOnce(viewModel.getProfile(userId), profileResponseResource -> {

            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case SUCCESS:

                    ProfileResponse response = profileResponseResource.data;

                    if (response != null && response.getUserProfile() != null) {

                        profileData data = response.getUserProfile();

                        myId = data.getId();

                        isFav = data.getIsFav();
                        favStatus = data.getFavStatus();

//                        getCreators();


                        if (data.getIsFav() == 0) {

                            searchCard.setVisibility(View.VISIBLE);
                            isOnlineMode = true;
                            getCreators();

                        } else {

                            if ("online".equalsIgnoreCase(data.getStatus())) {
                                isOnlineMode = false;
                                searchCard.setVisibility(View.GONE);
                                searchInput.setText("");
                                adapter.setData(new ArrayList<>());
                                loadWaitlist();
                            } else {
                                isOnlineMode = true;
                                searchCard.setVisibility(View.VISIBLE);
                                getCreators();
                            }
                        }

                        if (data.getIsFav() == 1) {

                            switchFabContainer.setVisibility(View.VISIBLE);

                            availabilitySwitch.setVisibility(View.VISIBLE);

                            String currentStatus = data.getStatus();

                            availabilitySwitch.setOnCheckedChangeListener(null);

                            availabilitySwitch.setChecked("online".equals(currentStatus));
                            availabilitySwitch.setText("online".equals(currentStatus) ? "Online" : "Offline");

                            availabilitySwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {


                                resetAllShimmers();

                                String status = isChecked ? "online" : "offline";

                                viewModel.toggleAvailability(status)
                                        .observe(getViewLifecycleOwner(), responsed -> {

                                            if (responsed == null) return;

                                            switch (responsed.status) {

                                                case SUCCESS:

                                                    if (responsed.data != null) {

                                                        String newStatus = responsed.data.getAvailabilityStatus();
                                                        boolean isOnline = "online".equalsIgnoreCase(newStatus);

                                                        availabilitySwitch.setChecked(isOnline);
                                                        availabilitySwitch.setText(isOnline ? "Online" : "Offline");

//                                                        if (isOnline) {
//
//
//                                                            isOnlineMode = false;
//
//                                                            recyclerView.setVisibility(View.GONE);
////                                                    progressBar.setVisibility(View.VISIBLE);
//
//                                                            searchCard.setVisibility(View.GONE);
//                                                            searchInput.setText("");
//
//                                                            adapter.setData(new ArrayList<>());
//                                                            recyclerView.setAdapter(null);
//
//                                                            loadWaitlist();
//
//                                                        } else {
//                                                            isOnlineMode = true;
//                                                            searchCard.setVisibility(View.VISIBLE);
//                                                            getCreators();
//                                                        }

                                                        if (isOnline) {

                                                            isSwitchingMode = true;

                                                            isOnlineMode = false;

                                                            searchCard.setVisibility(View.GONE);

                                                            searchInput.setText("");

                                                            adapter.setData(new ArrayList<>());

                                                            recyclerView.setAdapter(null);

                                                            loadWaitlist();

                                                            recyclerView.postDelayed(() -> {
                                                                isSwitchingMode = false;
                                                            }, 300);

                                                        } else {

                                                            isSwitchingMode = true;

                                                            isOnlineMode = true;

                                                            searchCard.setVisibility(View.VISIBLE);

                                                            getCreators();

                                                            recyclerView.postDelayed(() -> {
                                                                isSwitchingMode = false;
                                                            }, 300);
                                                        }
                                                    }
                                                    break;

                                                case ERROR:
                                                    Toast.makeText(requireContext(),
                                                            responsed.message,
                                                            Toast.LENGTH_SHORT).show();
                                                    break;
                                            }
                                        });
                            });

                        } else {
                            availabilitySwitch.setVisibility(View.GONE);
                        }
                    }
                    break;

                case ERROR:
                    Toast.makeText(requireContext(),
                            profileResponseResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void preloadCreatorAvatars(ArrayList<creatorData> creators) {
        if (!isAdded() || creators == null || creators.isEmpty()) return;
        int preloadCount = Math.min(8, creators.size());
        for (int i = 0; i < preloadCount; i++) {
            String avatar = creators.get(i).getAvatarUrl();
            if (avatar == null || avatar.isEmpty()) continue;
            String url = avatar.startsWith("http") ? avatar : com.genz.genztalks.network.ApiConstants.IMAGE_BASE_URL + avatar;
            Glide.with(this).load(url).preload(86, 86);
        }
    }

    private <T> void observeResourceOnce(LiveData<Resource<T>> liveData, Observer<Resource<T>> observer) {
        liveData.observe(getViewLifecycleOwner(), new Observer<Resource<T>>() {
            @Override
            public void onChanged(Resource<T> resource) {
                observer.onChanged(resource);
                if (resource != null && resource.status != Resource.Status.LOADING) {
                    liveData.removeObserver(this);
                }
            }
        });
    }
}