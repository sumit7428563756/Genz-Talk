package com.genz.genztalks.activities.profile;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.authentication.LoginActivity;
import com.genz.genztalks.activities.block.BlockedActivity;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.activities.followers.followerActivity;
import com.genz.genztalks.activities.following.followingActivity;
import com.genz.genztalks.activities.post.CreatePostActivity;
import com.genz.genztalks.activities.post.SavePostActivity;
import com.genz.genztalks.activities.setting.SettingActivity;
import com.genz.genztalks.activities.transaction.walletActivity;
import com.genz.genztalks.adapter.ConversationAdapter;
import com.genz.genztalks.adapter.ShareUserAdapter;
import com.genz.genztalks.adapter.UserprofileAdapter;
import com.genz.genztalks.adapter.profileAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.conversationData;
import com.genz.genztalks.model.data.followerData;
import com.genz.genztalks.model.data.followingData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.suggestData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.FollowResponse;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.model.response.SuggestResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class UserProfileActivity extends BaseActivity {

    private MainViewModel viewModel;

    private UserprofileAdapter adapter;

    private ImageView back, dots;

    private TextView name;

    private profileData profileData;

    private RecyclerView recyclerView;

    public boolean isFollowLoading = false;


    private static final int TYPE_PROFILE = 1;
    private static final int TYPE_BANNER = 2;

    private ProgressBar progressBar;

    private int userId;

    private int loggedInUserId;

    private View profileShimmer;

    private SwipeRefreshLayout swipeRefresh;

    private int selectedType = TYPE_PROFILE;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        setContentView(R.layout.activity_user_profile);
        setStatusBar(Color.BLACK);
//        getWindow().setStatusBarColor(android.graphics.Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);

        userLoginData user = SharedPref.getInstance(this).getUser();
        loggedInUserId = user.getId();
        name = findViewById(R.id.profileTxt);
        back = findViewById(R.id.back8);
        dots = findViewById(R.id.userDots);
        progressBar = findViewById(R.id.progressBar4);
        recyclerView = findViewById(R.id.userRecycler);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        profileShimmer = findViewById(R.id.profileShimmer);

        dots.setOnClickListener(v -> {

            if (userId == loggedInUserId) {
                showBottomSheet2();
            } else {
                showBottomSheet();
            }

        });

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        userId = getIntent().getIntExtra("USER_ID", -1);

        Log.d("PROFILE_ACTIVITY", "Received userId = " + userId);
        if (userId == -1) {
            Toast.makeText(this, "Invalid user", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(this, 2);

        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                int type = adapter.getItemViewType(position);
                return (type == 0 || type == 1) ? 2 : 1;
            }
        });


        recyclerView.setLayoutManager(layoutManager);

        adapter = new UserprofileAdapter(viewModel, new UserprofileAdapter.OnFollowClickListener() {
            @Override
            public void onFollowClick() {
                follow();
            }

            @Override
            public void onUnfollowClick() {
                Unfollow();
            }

            @Override
            public void onCancelRequestClick() {
                Unfollow();
            }

            @Override
            public void onUnblockClick() {
                unblockUser();
            }
        });


        adapter.setSuggestionFollowListener((model, position) -> {
            followSuggestionUser(model, position);
        });
        recyclerView.setAdapter(adapter);

        swipeRefresh.setOnRefreshListener(() -> {
            refreshAllData();
        });

        refreshAllData();
    }


    @Override
    protected void onResume() {
        super.onResume();

        refreshAllData();
    }

    private void refreshAllData() {

        swipeRefresh.setRefreshing(true);

        viewModel.getUserProfile(userId).removeObservers(this);
        viewModel.get_Suggest().removeObservers(this);

        getUserProfile();
        Suggestion();
    }

    private void refreshProfile() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        viewModel.getUserProfile(userId).removeObservers(this);
        viewModel.get_Suggest().removeObservers(this);

        getUserProfile();
        Suggestion();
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


    private void showProfileShimmer() {
        if (profileShimmer.getVisibility() != View.VISIBLE) {
            profileShimmer.setVisibility(View.VISIBLE);
            startShimmer(profileShimmer);
        }
        recyclerView.setVisibility(View.GONE);
    }

    private void hideProfileShimmer() {
        stopShimmer(profileShimmer);
        profileShimmer.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
    }



    private void getUserProfile() {

        viewModel.getUserProfile(userId).removeObservers(this);

        viewModel.getUserProfile(userId).observe(this, profileResponseResource -> {
            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    showProfileShimmer();
                    break;

                case SUCCESS:
                  hideProfileShimmer();
                    swipeRefresh.setRefreshing(false);


                    ProfileResponse response = profileResponseResource.data;
                    if (response == null || response.getUserProfile() == null) return;

                    profileData = response.getUserProfile();   // IMPORTANT

                    adapter.setProfileData(profileData);

                    userLoginData user = SharedPref.getInstance(this).getUser();
                    int loggedInUserId = user.getId();

                    name.setText(profileData.getFullName());

                    boolean isPrivate = profileData.getIsPrivate() == 1;
                    boolean isFollowing = profileData.getIsFollowing() != null && profileData.getIsFollowing();
                    boolean isOwnProfile = profileData.getId() == loggedInUserId;

                    if (isPrivate && !isFollowing && !isOwnProfile) {
                        adapter.setPostList(new ArrayList<>());
                    } else {
                        adapter.setPostList(profileData.getPosts());
                    }
                    break;

                case ERROR:
                    hideProfileShimmer();
                    swipeRefresh.setRefreshing(false);
                    Toast.makeText(this, profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    public void showBottomSheet2() {

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_layout, null);
        dialog.setContentView(view);

        TextView textSave = view.findViewById(R.id.textSave);
        TextView editprofiletxt = view.findViewById(R.id.editprofiletxt);
        TextView follower = view.findViewById(R.id.follower);
        TextView blocked = view.findViewById(R.id.blocked);
        TextView following = view.findViewById(R.id.following);
        TextView logout = view.findViewById(R.id.logout);
//        TextView delete = view.findViewById(R.id.delete);
        TextView wallet = view.findViewById(R.id.textWallet);
        TextView settings = view.findViewById(R.id.settings);

        View clickSave = view.findViewById(R.id.clickSave);
        View clickEditProfile = view.findViewById(R.id.clickEditProfile);
        View clickfollower = view.findViewById(R.id.clickfollower);
        View clickBlocked = view.findViewById(R.id.clickBlock);
        View clickfollowing = view.findViewById(R.id.clickfollowing);
        View clicklogout = view.findViewById(R.id.clickLogout);
//        View clickDelete = view.findViewById(R.id.clickDelete);
        View clickWallet = view.findViewById(R.id.clickWallet);
        View clickSettings = view.findViewById(R.id.clickSettings);


        View.OnClickListener settingClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, SettingActivity.class));
        };
        settings.setOnClickListener(settingClick);
        clickSettings.setOnClickListener(settingClick);

        View.OnClickListener walletClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, walletActivity.class));
        };
        wallet.setOnClickListener(walletClick);
        clickWallet.setOnClickListener(walletClick);

        View.OnClickListener saveClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, SavePostActivity.class));
        };
        textSave.setOnClickListener(saveClick);
        clickSave.setOnClickListener(saveClick);

        View.OnClickListener editClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, editActivity.class));
        };
        editprofiletxt.setOnClickListener(editClick);
        clickEditProfile.setOnClickListener(editClick);

        View.OnClickListener followerClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, followerActivity.class));
        };
        follower.setOnClickListener(followerClick);
        clickfollower.setOnClickListener(followerClick);

        View.OnClickListener BlockClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, BlockedActivity.class));
        };
        blocked.setOnClickListener(BlockClick);
        clickBlocked.setOnClickListener(BlockClick);

        View.OnClickListener followingClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(this, followingActivity.class));
        };
        following.setOnClickListener(followingClick);
        clickfollowing.setOnClickListener(followingClick);

        View.OnClickListener logoutClick = v -> {
            dialog.dismiss();

            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                logoutDialog();
            }, 200);
        };

        logout.setOnClickListener(logoutClick);
        clicklogout.setOnClickListener(logoutClick);

//        View.OnClickListener deleteClick = v -> {
//            dialog.dismiss();
//
//            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
//                deleteAccountDialog();
//            }, 200);
//        };
//
//        delete.setOnClickListener(deleteClick);
//        clickDelete.setOnClickListener(deleteClick);


        dialog.show();
    }


    private void logoutDialog() {

        if (isFinishing() || isDestroyed()) return;

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.logout_dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);


            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog.getWindow().setDimAmount(0f);
        }

        dialog.setCancelable(true);

        dialog.findViewById(R.id.cancelbtn).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.cross).setOnClickListener(v -> dialog.dismiss());

        dialog.findViewById(R.id.logoutbtn).setOnClickListener(v -> {
            dialog.dismiss();
            logout();
        });

        dialog.show();
    }


    private void deleteAccountDialog() {

        if (isFinishing() || isDestroyed()) return;

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.delete_account_dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);

            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog.getWindow().setDimAmount(0f);
        }

        dialog.setCancelable(true);

        dialog.findViewById(R.id.cancelbtn).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.cross).setOnClickListener(v -> dialog.dismiss());

        View deleteBtn = dialog.findViewById(R.id.deletebtn);

        deleteBtn.setOnClickListener(v -> {

            deleteBtn.setEnabled(false);

            viewModel.delete().observe(this, response -> {

                if (response == null) return;

                switch (response.status) {

                    case LOADING:
                        break;

                    case SUCCESS:
                        deleteBtn.setEnabled(true);

                        if (response.data != null) {

                            if (response.data.getDeleted()) {
                                dialog.dismiss();
                                logout();
                            } else {
                                Toast.makeText(this,
                                        response.data.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                        break;

                    case ERROR:
                        deleteBtn.setEnabled(true);

                        Toast.makeText(this,
                                response.message,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });
        });

        dialog.show();
    }


    private void logout() {

        SocketManager.getInstance().disconnect();
        SharedPref.getInstance(this).clear();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        finish();
    }


    public void showBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_layout4, null);
        dialog.setContentView(view);


        TextView textShare = view.findViewById(R.id.textShare);
        TextView textBlock = view.findViewById(R.id.textBlock);
        TextView textSpam = view.findViewById(R.id.textSpam);
        TextView textUnblock = view.findViewById(R.id.textUnblock);
        View clickBlock = view.findViewById(R.id.clickBlock);
        View clickShare = view.findViewById(R.id.clickShare);
        View clickSpam = view.findViewById(R.id.clickSpam);
        View clickUnblock = view.findViewById(R.id.clickUnblock);
        ImageView iconUnblock = view.findViewById(R.id.iconUnblock);
        ImageView iconBlock = view.findViewById(R.id.iconBlock);


        boolean isBlocked = profileData != null && profileData.getBlocked();


        if (isBlocked) {
            textUnblock.setVisibility(View.VISIBLE);
            clickUnblock.setVisibility(View.VISIBLE);
            iconUnblock.setVisibility(View.VISIBLE);

            textBlock.setVisibility(View.GONE);
            clickBlock.setVisibility(View.GONE);
            iconBlock.setVisibility(View.GONE);
        } else {
            textBlock.setVisibility(View.VISIBLE);
            clickBlock.setVisibility(View.VISIBLE);
            iconBlock.setVisibility(View.VISIBLE);

            textUnblock.setVisibility(View.GONE);
            clickUnblock.setVisibility(View.GONE);
            iconUnblock.setVisibility(View.GONE);
        }

        View.OnClickListener shareClick = v -> {
            dialog.dismiss();
            openShareProfileBottomSheet(userId);
        };

        textShare.setOnClickListener(shareClick);
        clickShare.setOnClickListener(shareClick);


        View.OnClickListener blockClick = v -> {
            dialog.dismiss();
            blockUser();
        };

        textBlock.setOnClickListener(blockClick);
        clickBlock.setOnClickListener(blockClick);


        View.OnClickListener UnblockClick = v -> {
            dialog.dismiss();
            unblockUser();
        };

        textUnblock.setOnClickListener(UnblockClick);
        clickUnblock.setOnClickListener(UnblockClick);

        View.OnClickListener spamClick = v -> {
            dialog.dismiss();
            showReportDialog();
        };

        textSpam.setOnClickListener(spamClick);
        clickSpam.setOnClickListener(spamClick);

        dialog.show();
    }


    private void blockUser() {

        progressBar.setVisibility(View.VISIBLE);

        viewModel.block(userId).observe(this, blockResource -> {

            if (blockResource == null) return;

            switch (blockResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "User Blocked", Toast.LENGTH_SHORT).show();

                    finish();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, blockResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }



    private void unblockUser() {

        progressBar.setVisibility(View.VISIBLE);

        viewModel.Unblock(userId).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "User Unblocked", Toast.LENGTH_SHORT).show();

                    if (profileData != null) {
                        profileData.setIsFollowing(false);
                        profileData.setRequested(false);

                        profileData.setBlocked(false);

                        adapter.setProfileData(profileData);
                        adapter.notifyDataSetChanged();
                    }

                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void reportUser(String reason) {

        progressBar.setVisibility(View.VISIBLE);

        viewModel.Report(userId, reason).observe(this, reportResource -> {

            if (reportResource == null) return;

            switch (reportResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "User Reported", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, reportResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void showReportDialog() {

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);

        View view = getLayoutInflater().inflate(R.layout.dialog_report_reason, null);
        builder.setView(view);

        EditText reasonEdit = view.findViewById(R.id.reasonEdit);
        View confirmBtn = view.findViewById(R.id.confirmBtn);

        android.app.AlertDialog dialog = builder.create();
        dialog.show();

        confirmBtn.setOnClickListener(v -> {

            String reason = reasonEdit.getText().toString().trim();

            if (reason.isEmpty()) {
                reasonEdit.setError("Enter reason");
                return;
            }

            int wordCount = reason.split("\\s+").length;

            if (wordCount > 50) {
                reasonEdit.setError("Max 50 words allowed");
                return;
            }

            dialog.dismiss();
            reportUser(reason);
        });
    }


    public void openShareProfileBottomSheet(int profileUserId) {

        BottomSheetDialog dialog = new BottomSheetDialog(this);

        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_share, null, false);

        RecyclerView recyclerView = view.findViewById(R.id.shareRecycler);
        ProgressBar progressBar = view.findViewById(R.id.Progressbar);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));

        List<Integer> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<String> profiles = new ArrayList<>();

        ShareUserAdapter adapter =
                new ShareUserAdapter(this, ids, names, profiles, userId -> {

                    sendProfileToUser(userId, profileUserId);
                    dialog.dismiss();
                });

        recyclerView.setAdapter(adapter);

        progressBar.setVisibility(View.VISIBLE);

        Set<Integer> uniqueIds = new HashSet<>();


        // FOLLOWERS
        viewModel.getFollower().observe(this, resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS &&
                    resource.data != null &&
                    resource.data.getFollowers() != null) {

                for (followerData f : resource.data.getFollowers()) {

                    if (!uniqueIds.contains(f.getId())) {

                        uniqueIds.add(f.getId());

                        ids.add(f.getId());
                        names.add(f.getFullName());

                        profiles.add(
                                ApiConstants.IMAGE_BASE_URL + f.getAvatarUrl()
                        );
                    }
                }

                adapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
            }
        });


        // FOLLOWING
        viewModel.getFollowing().observe(this, resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS &&
                    resource.data != null &&
                    resource.data.getFollowing() != null) {

                for (followingData f : resource.data.getFollowing()) {

                    if (!uniqueIds.contains(f.getId())) {

                        uniqueIds.add(f.getId());

                        ids.add(f.getId());
                        names.add(f.getFullName());

                        profiles.add(
                                ApiConstants.IMAGE_BASE_URL + f.getAvatarUrl()
                        );
                    }
                }

                adapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
            }
        });

        dialog.setContentView(view);
        dialog.show();
    }


    private void sendProfileToUser(int receiverId, int sharedProfileId) {

        if (profileData == null) {
            Toast.makeText(this, "Profile data not loaded", Toast.LENGTH_SHORT).show();
            return;
        }

        try {

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("shared_id", sharedProfileId);
            jsonObject.put("username", profileData.getUsername());
            jsonObject.put("full_name", profileData.getFullName());
            jsonObject.put("avatar", profileData.getAvatarUrl());

            String content = jsonObject.toString();

            viewModel.sendMessage(
                    receiverId,
                    content,
                    "profile_share",
                    null
            ).removeObservers(this);

            viewModel.sendMessage(
                    receiverId,
                    content,
                    "profile_share",
                    null
            ).observe(this, resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case SUCCESS:
                        Toast.makeText(this,
                                "Profile Shared Successfully",
                                Toast.LENGTH_SHORT).show();
                        break;

                    case ERROR:
                        Toast.makeText(this,
                                resource.message,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private void followSuggestionUser(suggestData model, int position) {

        viewModel.follow(model.getId()).observe(this, followResource -> {

            if (followResource == null) return;

            switch (followResource.status) {

                case SUCCESS:
                    Toast.makeText(this, "Followed " + model.getFullName(), Toast.LENGTH_SHORT).show();

                    model.setFollowing(true);

                    adapter.notifyItemChanged(1);
                    break;

                case ERROR:
                    Toast.makeText(this, followResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void unfollowSuggestionUser(suggestData model, int position) {

        viewModel.unfollow(model.getId()).observe(this, followResource -> {

            if (followResource == null) return;

            switch (followResource.status) {

                case SUCCESS:

                    FollowResponse response = followResource.data;
                    if (response == null) return;

                    model.setFollowing(true);

                    adapter.notifyItemChanged(1);

                    Toast.makeText(this, "Unfollowed " + model.getFullName(), Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    Toast.makeText(this, followResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    public static <T> void observeOnce(LiveData<T> liveData, LifecycleOwner owner, Observer<T> observer) {
        liveData.observe(owner, new Observer<T>() {
            @Override
            public void onChanged(T t) {
                liveData.removeObserver(this);
                observer.onChanged(t);
            }
        });
    }

    private void follow() {

        if (isFollowLoading) return;
        isFollowLoading = true;

        adapter.setFollowLoading(true);

        viewModel.follow(userId).removeObservers(this);

        viewModel.follow(userId).observe(this, followResource -> {

            if (followResource == null) return;

            switch (followResource.status) {

                case LOADING:
                    adapter.setFollowLoading(true);
                    break;

                case SUCCESS:
                    isFollowLoading = false;
                    adapter.setFollowLoading(false);

                    Toast.makeText(this, "Follow Success", Toast.LENGTH_SHORT).show();

                    if (profileData != null) {

                        if (profileData.getIsPrivate() == 1) {
                            profileData.setRequested(true);
                            profileData.setIsFollowing(false);
                        } else {
                            profileData.setIsFollowing(true);
                            profileData.setRequested(false);

                            int count = profileData.getFollowersCount();
                            profileData.setFollowersCount(count + 1);
                        }

                        adapter.setProfileData(profileData);
                    }
                    break;

                case ERROR:
                    isFollowLoading = false;
                    adapter.setFollowLoading(false);

                    Toast.makeText(this, followResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void Unfollow() {

        if (isFollowLoading) return;
        isFollowLoading = true;

        adapter.setFollowLoading(true);

        viewModel.unfollow(userId).removeObservers(this);

        viewModel.unfollow(userId).observe(this, followResource -> {

            if (followResource == null) return;

            switch (followResource.status) {

                case LOADING:
                    adapter.setFollowLoading(true);
                    break;

                case SUCCESS:
                    isFollowLoading = false;
                    adapter.setFollowLoading(false);

                    Toast.makeText(this, "Unfollow Success", Toast.LENGTH_SHORT).show();
                    if (profileData != null) {
                        profileData.setIsFollowing(false);
                        profileData.setRequested(false);

                        int count = profileData.getFollowersCount();
                        profileData.setFollowersCount(Math.max(0, count - 1));

                        adapter.setProfileData(profileData);
                    }
                    break;

                case ERROR:
                    isFollowLoading = false;
                    adapter.setFollowLoading(false);

                    Toast.makeText(this, followResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void Suggestion() {

        viewModel.get_Suggest().removeObservers(this);

        viewModel.get_Suggest().observe(this, suggestResource -> {
            if (suggestResource == null) return;

            switch (suggestResource.status) {

                case LOADING:
//                    progressBar.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);

                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    recyclerView.setVisibility(View.VISIBLE);

                    SuggestResponse response = suggestResource.data;
                    if (response == null || response.getSuggestions() == null) return;

                    List<suggestData> filteredList = new ArrayList<>();

                    for (suggestData s : response.getSuggestions()) {
                        if (s.getId() != userId) {
                            filteredList.add(s);
                        }
                    }
                    adapter.setSuggestions(filteredList);
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);
                    recyclerView.setVisibility(View.GONE);
                    Toast.makeText(this, suggestResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


}
