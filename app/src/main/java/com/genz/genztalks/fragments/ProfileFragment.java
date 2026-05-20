package com.genz.genztalks.fragments;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.authentication.LoginActivity;
import com.genz.genztalks.activities.block.BlockedActivity;
import com.genz.genztalks.activities.followers.followerActivity;
import com.genz.genztalks.activities.following.followingActivity;
import com.genz.genztalks.activities.post.CreatePostActivity;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.activities.post.SavePostActivity;
import com.genz.genztalks.activities.setting.SettingActivity;
import com.genz.genztalks.activities.transaction.walletActivity;
import com.genz.genztalks.activities.wallet.topUpActivity;
import com.genz.genztalks.adapter.ConversationAdapter;
import com.genz.genztalks.adapter.ShareUserAdapter;
import com.genz.genztalks.helper.FullScreenImageActivity;
import com.genz.genztalks.adapter.profileAdapter;
import com.genz.genztalks.model.data.conversationData;
import com.genz.genztalks.model.data.followerData;
import com.genz.genztalks.model.data.followingData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.suggestData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.FollowResponse;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.model.response.SuggestResponse;
import com.genz.genztalks.model.response.userPostResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class ProfileFragment extends Fragment {

    private MainViewModel viewModel;
    private profileAdapter adapter;

    private ImageView back, more, dots;
    private ImageView selectedImageView;

    private TextView txt;

    private RecyclerView recyclerView;

    private Uri cameraImageUri;
    private profileData profileData;

    private SwipeRefreshLayout swipeRefresh;
    private boolean isImageChanged = false;

    private static final int TYPE_PROFILE = 1;
    private static final int TYPE_BANNER = 2;

    private  View profileShimmer;

    private ProgressBar progressBar;
    private int selectedType = TYPE_PROFILE;

    private boolean isFirstLoad = true;



    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    // Gallery launcher
    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                            Uri imageUri = result.getData().getData();
                            if (imageUri != null && selectedImageView != null) {
                                selectedImageView.setImageURI(imageUri);
                                isImageChanged = true;

                                if (selectedType == TYPE_PROFILE) {
                                    profileData.setAvatarUrl(imageUri.toString());
                                } else {
                                    profileData.setBannerUrl(imageUri.toString());
                                }

                                adapter.setProfileData(profileData);
                            }
                        }
                    });

    // Camera launcher
    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == getActivity().RESULT_OK && selectedImageView != null && cameraImageUri != null) {
                            selectedImageView.setImageURI(cameraImageUri);
                            isImageChanged = true;

                            if (selectedType == TYPE_PROFILE) {
                                profileData.setAvatarUrl(cameraImageUri.toString());
                            } else if (selectedType == TYPE_BANNER) {
                                profileData.setBannerUrl(cameraImageUri.toString());
                            }

                            adapter.setProfileData(profileData);
                        }
                    });

    @SuppressLint("MissingInflatedId")
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        back = view.findViewById(R.id.back);
        txt = view.findViewById(R.id.txt);
        more = view.findViewById(R.id.more);
        dots = view.findViewById(R.id.dots);
        progressBar = view.findViewById(R.id.progressBar4);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        profileShimmer = view.findViewById(R.id.profileShimmer);
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        if (requireActivity().getSupportFragmentManager().getBackStackEntryCount() > 0) {
                            requireActivity().getSupportFragmentManager().popBackStack();
                        } else {
                            requireActivity().finish();
                        }
                    }
                }
        );


        back.setVisibility(View.GONE);
        dots.setOnClickListener(v -> showBottomSheet());

        more.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), CreatePostActivity.class);
            startActivity(intent);
        });

        swipeRefresh.setOnRefreshListener(() -> {
            refreshProfileData();
        });
        setupRecycler(view);

//        getProfile();
//        getUserPost();
//        Suggestion();

        refreshProfileData();
    }

//    @Override
//    public void onResume() {
//        super.onResume();
//
//        if (isFirstLoad) {
//            refreshProfileData();
//            isFirstLoad = false;
//        }
//    }

    private void refreshProfileData() {
        getProfile();
        getUserPost();
        Suggestion();
    }

    private void stopRefresh() {
        if (swipeRefresh != null && swipeRefresh.isRefreshing()) {
            swipeRefresh.setRefreshing(false);
        }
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

    private void getProfile() {

        userLoginData user = SharedPref.getInstance(requireContext()).getUser();
        int userId = user.getId();

        viewModel.getProfile(userId).observe(getViewLifecycleOwner(), profileResponseResource -> {

            if (profileResponseResource == null) return;

            switch (profileResponseResource.status) {

                case LOADING:
                    showProfileShimmer();
                    break;

                case SUCCESS:
                    hideProfileShimmer();

                    ProfileResponse response = profileResponseResource.data;
                    if (response != null && response.getUserProfile() != null) {

                        profileData  = response.getUserProfile();

                        txt.setText(profileData.getUsername() != null ? profileData.getUsername() : "");

                        adapter.setProfileData(profileData);
                        adapter.notifyItemChanged(0);
                        stopRefresh();
                    }
                    break;

                case ERROR:
                    hideProfileShimmer();
                    stopRefresh();
                    Toast.makeText(getContext(), profileResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void followSuggestionUser(suggestData model, int position) {

        viewModel.follow(model.getId()).observe(getViewLifecycleOwner(), followResource -> {

            if (followResource == null) return;

            switch (followResource.status) {

                case SUCCESS:
                    FollowResponse response = followResource.data;
                    if (response == null) return;

                    model.setFollowing(true);

                    if (profileData != null) {

                        Integer currentFollowing = profileData.getFollowingCount();

                        if (currentFollowing == null) currentFollowing = 0;

                        profileData.setFollowingCount(currentFollowing + 1);

                        adapter.notifyItemChanged(0);
                        stopRefresh();
                    }

                    adapter.notifyItemChanged(1);

                    Toast.makeText(getContext(),
                            "Followed " + model.getFullName(),
                            Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    stopRefresh();
                    Toast.makeText(getContext(),
                            followResource.message,
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }



    private void logout() {

        SocketManager.getInstance().disconnect();
        SharedPref.getInstance(requireContext()).clear();

        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        requireActivity().finish();
    }


    private void clearFcmTokenAndLogout() {

        viewModel.fcmToken("").observe(getViewLifecycleOwner(), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    // optional loader
                    break;

                case SUCCESS:
                    logout();
                    break;

                case ERROR:
                    // Even if API fails, still logout (important)
                    logout();
                    break;
            }
        });
    }

    public void getUserPost() {
        userLoginData user = SharedPref.getInstance(requireContext()).getUser();
        int userId = user.getId();

        int limit = 20;
        int offset = 0;

        viewModel.userPosts(userId, limit, offset).observe(getViewLifecycleOwner(), postResponseResource -> {

            if (postResponseResource == null) return;

            switch (postResponseResource.status) {

                case LOADING:
//                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);

                    userPostResponse response = postResponseResource.data;
                    if (response != null && response.getUserPost() != null && adapter != null) {
                        adapter.setPostList(response.getUserPost());
                    }
                    stopRefresh();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    stopRefresh();
                    Toast.makeText(getContext(), postResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void Suggestion() {

        userLoginData user = SharedPref.getInstance(requireContext()).getUser();
        int userId = user.getId();

        viewModel.get_Suggest().observe(getViewLifecycleOwner(), suggestResource -> {

            if (suggestResource == null) return;

            switch (suggestResource.status) {

                case LOADING:
//                    progressBar.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                    break;

                case SUCCESS:
//                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    SuggestResponse response = suggestResource.data;
                    if (response != null && response.getSuggestions() != null) {
                        List<suggestData> filteredList = new ArrayList<>();

                        for (suggestData s : response.getSuggestions()) {
                            if (s.getId() != userId) {
                                filteredList.add(s);
                            }
                        }

                        adapter.setSuggestions(filteredList);
                    }
                    stopRefresh();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.GONE);
                    stopRefresh();
                    Toast.makeText(getContext(), suggestResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    public void showBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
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
            startActivity(new Intent(getContext(), SettingActivity.class));
        };
        settings.setOnClickListener(settingClick);
        clickSettings.setOnClickListener(settingClick);

        View.OnClickListener walletClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), walletActivity.class));
        };
        wallet.setOnClickListener(walletClick);
        clickWallet.setOnClickListener(walletClick);

        View.OnClickListener saveClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), SavePostActivity.class));
        };
        textSave.setOnClickListener(saveClick);
        clickSave.setOnClickListener(saveClick);

        View.OnClickListener editClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), editActivity.class));
        };
        editprofiletxt.setOnClickListener(editClick);
        clickEditProfile.setOnClickListener(editClick);

        View.OnClickListener followerClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), followerActivity.class));
        };
        follower.setOnClickListener(followerClick);
        clickfollower.setOnClickListener(followerClick);

        View.OnClickListener BlockClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), BlockedActivity.class));
        };
        blocked.setOnClickListener(BlockClick);
        clickBlocked.setOnClickListener(BlockClick);

        View.OnClickListener followingClick = v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), followingActivity.class));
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

        if (!isAdded() || getActivity() == null) return;

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.logout_dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);

            dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog.getWindow().setDimAmount(0.55f);
        }

        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        dialog.findViewById(R.id.cancelbtn).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.cross).setOnClickListener(v -> dialog.dismiss());

        dialog.findViewById(R.id.logoutbtn).setOnClickListener(v -> {
            dialog.dismiss();
            clearFcmTokenAndLogout();
        });

        dialog.show();
    }


    private void deleteAccountDialog() {

        if (!isAdded() || getActivity() == null) return;

        Dialog dialog = new Dialog(requireContext());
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

            viewModel.delete().observe(getViewLifecycleOwner(), response -> {

                if (response == null) return;

                switch (response.status) {

                    case LOADING:
                        break;

                    case SUCCESS:
                        deleteBtn.setEnabled(true);

                        if (response.data != null) {

                            if (response.data.getDeleted()) {
                                dialog.dismiss();
                                clearFcmTokenAndLogout();
                            } else {
                                Toast.makeText(requireContext(),
                                        response.data.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                        stopRefresh();
                        break;

                    case ERROR:
                        deleteBtn.setEnabled(true);
                        stopRefresh();
                        Toast.makeText(requireContext(),
                                response.message,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });
        });

        dialog.show();
    }



    public void openShareProfileBottomSheet(int profileUserId) {

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.bottom_sheet_share, null, false);

        RecyclerView recyclerView = view.findViewById(R.id.shareRecycler);
        ProgressBar progressBar = view.findViewById(R.id.Progressbar);

        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));

        List<Integer> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<String> profiles = new ArrayList<>();

        ShareUserAdapter adapter =
                new ShareUserAdapter(getContext(), ids, names, profiles, userId -> {
                    sendProfileToUser(userId, profileUserId);
                    dialog.dismiss();
                });

        recyclerView.setAdapter(adapter);

        progressBar.setVisibility(View.VISIBLE);

        Set<Integer> uniqueIds = new HashSet<>();


        // FOLLOWERS
        viewModel.getFollower().observe(getViewLifecycleOwner(), resource -> {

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
        viewModel.getFollowing().observe(getViewLifecycleOwner(), resource -> {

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
            Toast.makeText(requireContext(), "Profile not loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }

        if (profileData == null) return;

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
            ).observe(getViewLifecycleOwner(), resource -> {

                if (resource == null) return;

                switch (resource.status) {

                    case SUCCESS:
                        Toast.makeText(requireContext(),
                                "Profile Shared Successfully",
                                Toast.LENGTH_SHORT).show();
                        stopRefresh();
                        break;

                    case ERROR:
                        stopRefresh();
                        Toast.makeText(requireContext(),
                                resource.message,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void profilePickerDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.profile_picker);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        dialog.getWindow().setGravity(Gravity.CENTER);

        dialog.findViewById(R.id.profileText).setOnClickListener(v -> {
            dialog.dismiss();

            userLoginData user = SharedPref.getInstance(requireContext()).getUser();
            int userId = user.getId();

            Intent intent = new Intent(getContext(), FullScreenImageActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        dialog.findViewById(R.id.edit2).setOnClickListener(v -> {
            dialog.dismiss();
            startActivity(new Intent(getContext(), editActivity.class));
        });

        dialog.show();
    }

    private void setupRecycler(View rootView) {
        recyclerView = rootView.findViewById(R.id.profileList);

        adapter = new profileAdapter(10, (imageView, type) -> {
            selectedImageView = imageView;
            selectedType = type;

            if (type == TYPE_PROFILE) {
                profilePickerDialog();
            }
        }, viewModel);

        adapter.setSuggestionFollowListener(this::followSuggestionUser);
        adapter.setLogoutCallback(this::logoutDialog);


        adapter.setOnShareProfileClickListener(userId -> {
            openShareProfileBottomSheet(userId);
        });

        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 2);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                int type = adapter.getItemViewType(position);
                return (type == 0 || type == 1) ? 2 : 1;
            }
        });

        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }
}
