package com.genz.genztalks.fragments;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.activities.authentication.LoginActivity;
import com.genz.genztalks.activities.home.HomeActivity2;
import com.genz.genztalks.activities.profile.UserProfileActivity;
import com.genz.genztalks.activities.story.UserStoryActivity;
import com.genz.genztalks.adapter.CommentAdapter;
import com.genz.genztalks.adapter.ConversationAdapter;
import com.genz.genztalks.adapter.HomeAdapter;
import com.genz.genztalks.adapter.ShareUserAdapter;
import com.genz.genztalks.helper.CommentItem;
import com.genz.genztalks.helper.UnreadState;
import com.genz.genztalks.model.data.conversationData;
import com.genz.genztalks.model.data.feedData;
import com.genz.genztalks.model.data.followerData;
import com.genz.genztalks.model.data.followingData;
import com.genz.genztalks.model.data.MediaData;
import com.genz.genztalks.model.data.getCommentData;
import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.replyData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.CommentResponse;
import com.genz.genztalks.model.response.GetFeedResponse;
import com.genz.genztalks.model.response.replyResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.ExoPlayerManager;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class HomeFragment extends Fragment {

    private MainViewModel viewModel;
    private ProgressBar progressBar;
    private HomeAdapter homeAdapter;

    private RecyclerView recyclerView;

    private int limit = 20;
    private int offset = 0;
    private boolean isLoadingFeed = false;
    private SwipeRefreshLayout swipeRefresh;
    private int clickedPosition = -1;
    private feedData clickedModel = null;


    private  View shimmerLayout;
    private boolean unreadObserverBound = false;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }


    private final androidx.activity.result.ActivityResultLauncher<Intent> storyLauncher =
            registerForActivityResult(new androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {

                            int userId = result.getData().getIntExtra("VIEWED_USER_ID", -1);

                            if (userId != -1) {
                                homeAdapter.markStoryAsViewed(userId);
                            }
                        }
                    });

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.homeRecycler);
        progressBar = view.findViewById(R.id.homeProgress);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        shimmerLayout = view.findViewById(R.id.shimmerLayout);

        startShimmer(shimmerLayout);

        requireActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(),
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        requireActivity().finishAffinity();
                    }
                }
        );

        userLoginData User =
                SharedPref.getInstance(requireContext()).getUser();

        int myID = User.getId();

        homeAdapter = new HomeAdapter(

                myID,
                (model, position) -> {
                    clickedModel = model;
                    clickedPosition = position;
                    likes();
                },

                (model, position) -> openCommentSheet(model, position),

                (model, position) -> {
                    clickedModel = model;
                    clickedPosition = position;
                    Save();
                },
                (model, position) -> {
                    openShareBottomSheet(model, position);
                },
                userId -> {

                    userLoginData user =
                            SharedPref.getInstance(requireContext()).getUser();

                    int myId = user.getId();

                    if (userId == myId) {

                        ((HomeActivity2) requireActivity()).openProfileFragment();

                    } else {

                        Intent intent =
                                new Intent(requireContext(), UserProfileActivity.class);

                        intent.putExtra("USER_ID", userId);
                        startActivity(intent);
                    }

                },
                (model) -> showReportDialog(model),
                (model, position) -> {
                    deletePost(model, position);
                }

        );

        UnreadState.getNotifications().observe(getViewLifecycleOwner(), count -> {
            if (homeAdapter != null) {
                homeAdapter.setNotificationCount(count);
            }
        });

        recyclerView.setItemAnimator(null);
        recyclerView.setHasFixedSize(true);

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (newState == RecyclerView.SCROLL_STATE_IDLE) {

                    LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                    if (lm == null) return;

                    int first = lm.findFirstVisibleItemPosition();
                    int last = lm.findLastVisibleItemPosition();

                    int bestPos = -1;
                    int maxVisibleHeight = 0;

                    for (int i = first; i <= last; i++) {

                        View view = lm.findViewByPosition(i);
                        if (view == null) continue;

                        int visibleHeight = Math.min(view.getBottom(), recyclerView.getHeight())
                                - Math.max(view.getTop(), 0);

                        if (visibleHeight > maxVisibleHeight) {
                            maxVisibleHeight = visibleHeight;
                            bestPos = i;
                        }
                    }

                    if (bestPos != -1) {

                        int viewType = homeAdapter.getItemViewType(bestPos);

                        if (viewType == 2 && maxVisibleHeight > recyclerView.getHeight() * 0.60f) {

                            int postPos = bestPos - 2;

                            homeAdapter.playVideoAt(postPos, recyclerView);

                        } else {
                            homeAdapter.stopAllVideos(recyclerView);
                        }
                    }
                }
            }
        });

        recyclerView.setItemViewCacheSize(20);
        recyclerView.setDrawingCacheEnabled(true);
        recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);

        homeAdapter.setOnStoryClickListener(userId -> {
            Intent intent = new Intent(requireContext(), UserStoryActivity.class);
            intent.putExtra("USER_ID", userId);
            storyLauncher.launch(intent);
        });


        recyclerView.setAdapter(homeAdapter);

        swipeRefresh.setOnRefreshListener(() -> {

            offset = 0;
            isLoadingFeed = false;


            homeAdapter.clearFeed();


            getStories();
            getFeed();

        });

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        observeUnreadCounts();
        getProfile();
        getStories();
        getFeed();

        if (homeAdapter.getPostCount() == 0) {
            offset = 0;
            getFeed();
        }
    }


//    @Override
//    public void onHiddenChanged(boolean hidden) {
//        super.onHiddenChanged(hidden);
//
//        if (hidden) {
//
//            Log.d("VIDEO_FIX", "HomeFragment hidden -> stop video");
//
//            if (homeAdapter != null && recyclerView != null) {
//                homeAdapter.stopAllVideos(recyclerView);
//            }
//
//            ExoPlayerManager.stop();
//            ExoPlayerManager.release();
//
//        } else {
//
//            recyclerView.postDelayed(() -> {
//
//                if (homeAdapter != null ) {
//
//                    autoPlayVideo(recyclerView);
//                }
//
//            }, 300);
//        }
//    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);

        if (hidden) {

            if (homeAdapter != null && recyclerView != null) {

                homeAdapter.stopAllVideos(recyclerView);
            }

            ExoPlayerManager.release();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);

        if (!isVisibleToUser) {

            if (homeAdapter != null && recyclerView != null) {
                homeAdapter.stopAllVideos(recyclerView);
            }

            ExoPlayerManager.stop();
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

                    }

                    ((HomeActivity2) requireActivity()).showChatBadge(chatCount);

                    if (homeAdapter != null) {
                        homeAdapter.setNotificationCount(notificationCount);
                    }

                    break;

                case ERROR:
                    Log.e("UNREAD_DEBUG", "Error: " + resource.message);
                    break;
            }
        });
    }


    private void showReportDialog(feedData model) {

        android.app.AlertDialog.Builder builder =
                new android.app.AlertDialog.Builder(requireContext());

        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_report_reason, null);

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

            dialog.dismiss();

            reportUser(model.getUserId(), reason);

        });
    }


    private void deletePost(feedData model, int position) {

        viewModel.deletePost(model.getId()).observe(getViewLifecycleOwner(), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    Toast.makeText(requireContext(), "Deleting...", Toast.LENGTH_SHORT).show();
                    break;

                case SUCCESS:
                    Toast.makeText(requireContext(), "Post deleted", Toast.LENGTH_SHORT).show();

                    if (homeAdapter != null) {
                        homeAdapter.removePost(position);
                    }

                    break;

                case ERROR:
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void reportUser(int userId, String reason) {

        progressBar.setVisibility(View.VISIBLE);

        observeResourceOnce(viewModel.Report(userId, reason), reportResource -> {

            if (reportResource == null) return;

            switch (reportResource.status) {

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "User Reported", Toast.LENGTH_SHORT).show();
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), reportResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void openShareBottomSheet(feedData model, int position) {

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

                    sharePostToUser(model, position, userId);
                    dialog.dismiss();
                });

        recyclerView.setAdapter(adapter);

        progressBar.setVisibility(View.VISIBLE);

        Set<Integer> uniqueIds = new HashSet<>();
        Runnable publishShareList = () -> {
            adapter.updateList(new ArrayList<>(ids), new ArrayList<>(names), new ArrayList<>(profiles));
            progressBar.setVisibility(View.GONE);
        };


        // FOLLOWERS
        observeResourceOnce(viewModel.getFollower(), resource -> {

            if (resource.status == Resource.Status.SUCCESS) {

                if (resource.data != null && resource.data.getFollowers() != null) {

                    for (followerData f : resource.data.getFollowers()) {

                        if (!uniqueIds.contains(f.getId())) {

                            uniqueIds.add(f.getId());

                            ids.add(f.getId());
                            names.add(f.getFullName());

                            profiles.add(ApiConstants.IMAGE_BASE_URL + f.getAvatarUrl());
                        }
                    }

                    publishShareList.run();
                }
            }
        });


        // FOLLOWING
        observeResourceOnce(viewModel.getFollowing(), resource -> {

            if (resource.status == Resource.Status.SUCCESS) {

                if (resource.data != null && resource.data.getFollowing() != null) {

                    for (followingData f : resource.data.getFollowing()) {

                        if (!uniqueIds.contains(f.getId())) {

                            uniqueIds.add(f.getId());

                            ids.add(f.getId());
                            names.add(f.getFullName());

                            profiles.add(ApiConstants.IMAGE_BASE_URL + f.getAvatarUrl());
                        }
                    }

                    publishShareList.run();
                }
            }
        });

        dialog.setContentView(view);
        dialog.show();
    }

    private void sharePostToUser(feedData model, int position, int receiverId) {

        observeResourceOnce(viewModel.Share(model.getId(), receiverId), resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS) {

                // Update model safely
                model.setSharesCount(
                        model.getSharesCount() + 1
                );

                homeAdapter.notifyItemChanged(position + 2);

                Toast.makeText(getContext(),
                        "Post Shared Successfully",
                        Toast.LENGTH_SHORT).show();
            }

            if (resource.status == Resource.Status.ERROR) {
                Toast.makeText(getContext(),
                        resource.message,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

//    private void getProfile() {
//        userLoginData user = SharedPref.getInstance(requireContext()).getUser();
//
//        observeResourceOnce(viewModel.getProfile(user.getId()), resource -> {
//            if (resource != null && resource.status == Resource.Status.SUCCESS &&
//                    resource.data != null && resource.data.getUserProfile() != null) {
//
//                homeAdapter.setProfileData(resource.data.getUserProfile());
//            }
//        });
//    }

    private void getProfile() {

        userLoginData user = SharedPref.getInstance(requireContext()).getUser();

        observeResourceOnce(viewModel.getProfile(user.getId()), resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS &&
                    resource.data != null &&
                    resource.data.getUserProfile() != null) {

                homeAdapter.setProfileData(resource.data.getUserProfile());
            }

            else if (resource.status == Resource.Status.ERROR) {


                if (resource.code == 401) {

                    SharedPref.getInstance(requireContext()).clear();

                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    requireActivity().finish();
                }
            }
        });
    }

    private void getStories() {
        observeResourceOnce(viewModel.getStories(), resource -> {
            if (resource != null &&
                    resource.status == Resource.Status.SUCCESS &&
                    resource.data != null &&
                    resource.data.getStories() != null) {

                homeAdapter.setStories(resource.data.getStories());
            }
            swipeRefresh.setRefreshing(false);
        });
    }


    private void getFeed() {
        if (isLoadingFeed) return;




        isLoadingFeed = true;


        shimmerLayout.setVisibility(View.VISIBLE);
        swipeRefresh.setVisibility(View.GONE);


        observeResourceOnce(viewModel.getFeed(limit, offset), resource -> {

            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS) {

                shimmerLayout.setVisibility(View.GONE);
                swipeRefresh.setVisibility(View.VISIBLE);
                swipeRefresh.setRefreshing(false);
                isLoadingFeed = false;

                GetFeedResponse response = resource.data;

                if (response != null && response.getFeedData() != null) {
                    for (feedData post : response.getFeedData()) {
                        if (post == null) continue;
                        List<MediaData> media = post.getMediaUrl();
                        int mediaCount = media == null ? 0 : media.size();
                        Log.d("FEED_MEDIA_DEBUG", "postId=" + post.getId() + " mediaCount=" + mediaCount);
                        if (media != null) {
                            for (int i = 0; i < media.size(); i++) {
                                MediaData item = media.get(i);
                                if (item == null) {
                                    Log.d("FEED_MEDIA_DEBUG", "postId=" + post.getId() + " media[" + i + "]=null");
                                    continue;
                                }
                                Log.d(
                                        "FEED_MEDIA_DEBUG",
                                        "postId=" + post.getId()
                                                + " media[" + i + "] type=" + item.getType()
                                                + " url=" + item.getUrl()
                                                + " thumbnail=" + item.getThumbnail()
                                );
                            }
                        }
                    }

                    boolean isFirstPage = (offset == 0);
                    homeAdapter.setPostList(response.getFeedData(), isFirstPage);

                    offset += limit;

                    if (isFirstPage) {
                        recyclerView.postDelayed(() -> autoPlayVideo(recyclerView), 300);
                    }
                }
            }

            if (resource.status == Resource.Status.ERROR) {
                shimmerLayout.setVisibility(View.GONE);
                swipeRefresh.setVisibility(View.VISIBLE);
                swipeRefresh.setRefreshing(false);
                isLoadingFeed = false;
                Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void likes() {
        if (clickedModel == null) return;

        observeResourceOnce(viewModel.Likes(clickedModel.getId()), resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                boolean serverLiked = resource.data.getIsLiked();
                clickedModel.setIsLiked(serverLiked ? 1 : 0);
                homeAdapter.notifyItemChanged(clickedPosition + 2);
            }
        });
    }


    private void Save() {
        if (clickedModel == null) return;

        observeResourceOnce(viewModel.Save(clickedModel.getId()), resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                boolean serverSaved = resource.data.isSaved();
                clickedModel.setIsSaved(serverSaved ? 1 : 0);
                homeAdapter.notifyItemChanged(clickedPosition + 2);
            }
        });
    }

    private void openCommentSheet(feedData model, int position) {

        final Integer[] replyParentId = {null};
        final boolean[] isReplyMode = {false};

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.bottom_sheet_comment, null);
        dialog.setContentView(view);

        EditText commentEdt = view.findViewById(R.id.commentEdt);
        FrameLayout sendBtn = view.findViewById(R.id.layoutSend);
        ProgressBar progress = view.findViewById(R.id.commentProgress);

        RecyclerView commentRecycler = view.findViewById(R.id.commentRecycler);
        commentRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));

        final CommentAdapter[] adapter = new CommentAdapter[1];

        adapter[0] = new CommentAdapter(requireContext(),
                new CommentAdapter.CommentActionListener() {


                    @Override
                    public void onLikeClick(int position, Object model) {

                        boolean currentState;

                        if (model instanceof getCommentData) {

                            getCommentData m = (getCommentData) model;
                            if (m.getId() == null) return;

                            currentState = m.getIsLiked() != null && m.getIsLiked() == 1;

                            adapter[0].updateLike(position, !currentState);

                            observeResourceOnce(viewModel.commentLike(m.getId()), res -> {
                                if (res != null && res.status == Resource.Status.SUCCESS && res.data != null) {
                                    adapter[0].updateLike(position, res.data.isLiked());
                                } else {
                                    adapter[0].updateLike(position, currentState);
                                }
                            });

                        } else if (model instanceof replyData) {

                            replyData m = (replyData) model;
                            if (m.getId() == null) return;

                            currentState = m.isLiked();

                            adapter[0].updateLike(position, !currentState);

                            observeResourceOnce(viewModel.commentLike(m.getId()), res -> {
                                if (res != null && res.status == Resource.Status.SUCCESS && res.data != null) {
                                    adapter[0].updateLike(position, res.data.isLiked());
                                } else {
                                    adapter[0].updateLike(position, currentState);
                                }
                            });
                        }
                    }

                    @Override
                    public void onReplyClick(int position, Object model) {

                        isReplyMode[0] = true;

                        if (model instanceof getCommentData) {

                            replyParentId[0] = ((getCommentData) model).getId();

                            commentEdt.setHint("Reply to " + ((getCommentData) model).getFullName());

                        } else if (model instanceof replyData) {

                            replyData reply = (replyData) model;

                            replyParentId[0] = reply.getParentId();

                            commentEdt.setHint("Reply to " + reply.getFullName());
                        }

                        commentEdt.requestFocus();
                    }

                    @Override
                    public void onViewRepliesClick(int position) {

                        CommentItem item = adapter[0].getItem(position);

                        if (item == null || item.type != CommentItem.TYPE_COMMENT || item.comment == null) {
                            return;
                        }

                        Integer commentId = item.comment.getId();
                        if (commentId == null) return;

                        if (item.replies == null || item.replies.isEmpty()) {

                            observeResourceOnce(viewModel.getReply(commentId), r -> {

                                if (r != null && r.status == Resource.Status.SUCCESS && r.data != null) {

                                    adapter[0].setRepliesToCommentById(
                                            commentId,
                                            r.data.getReplies()
                                    );

                                    adapter[0].toggleReplies(position);
                                }
                            });

                        } else {
                            adapter[0].toggleReplies(position);
                        }
                    }
                });

        commentRecycler.setAdapter(adapter[0]);

        observeResourceOnce(viewModel.getComments(model.getId(), 20, 0), resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    progress.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:
                    progress.setVisibility(View.GONE);

                    if (resource.data != null && resource.data.getComments() != null) {

                        List<getCommentData> comments = resource.data.getComments();
                        adapter[0].setComments(comments, true);


                        for (getCommentData c : comments) {

                            Integer commentId = c.getId();
                            if (commentId == null) continue;

                            observeResourceOnce(viewModel.getReply(commentId), r -> {

                                if (r != null && r.status == Resource.Status.SUCCESS && r.data != null) {

                                    adapter[0].setRepliesToCommentById(
                                            commentId,
                                            r.data.getReplies()
                                    );
                                }
                            });
                        }
                    }
                    break;

                case ERROR:
                    progress.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });

        sendBtn.setOnClickListener(v -> {

            String text = commentEdt.getText().toString().trim();

            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "Enter comment", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isReplyMode[0] && replyParentId[0] != null) {

                viewModel.reply(model.getId(), text, replyParentId[0])
                        .observe(getViewLifecycleOwner(), response -> {

                            if (response == null) return;

                            switch (response.status) {

                                case LOADING:
                                    progress.setVisibility(View.VISIBLE);
                                    sendBtn.setEnabled(false);
                                    break;

                                case SUCCESS:
                                    progress.setVisibility(View.GONE);
                                    sendBtn.setEnabled(true);

                                    if (response.data != null && response.data.getComment() != null) {

                                        replyData newReply = response.data.getComment();

                                        CommentItem parent = adapter[0].findCommentById(replyParentId[0]);

                                        if (parent != null) {

                                            if (parent.replies == null) {
                                                parent.replies = new ArrayList<>();
                                            }

                                            parent.replies.add(0, newReply);

                                            int parentPos = adapter[0].getPositionByCommentId(replyParentId[0]);

                                            if (parentPos != -1 && parent.isExpanded) {
                                                adapter[0].addSingleReply(parentPos, newReply);
                                            } else if (parentPos != -1) {
                                                adapter[0].notifyItemChanged(parentPos);
                                            }
                                        }
                                    }

                                    resetInput(commentEdt, isReplyMode, replyParentId);
                                    break;

                                case ERROR:
                                    progress.setVisibility(View.GONE);
                                    sendBtn.setEnabled(true);
                                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show();
                                    break;
                            }
                        });

            } else {

                viewModel.comment(model.getId(), text)
                        .observe(getViewLifecycleOwner(), response -> {

                            if (response == null) return;

                            switch (response.status) {

                                case LOADING:
                                    progress.setVisibility(View.VISIBLE);
                                    sendBtn.setEnabled(false);
                                    break;

                                case SUCCESS:
                                    progress.setVisibility(View.GONE);
                                    sendBtn.setEnabled(true);

                                    if (response.data != null && response.data.getComment() != null) {

                                        List<getCommentData> temp = new ArrayList<>();
                                        temp.add(response.data.getComment());

                                        adapter[0].setComments(temp, false);
                                    }

                                    resetInput(commentEdt, isReplyMode, replyParentId);
                                    break;

                                case ERROR:
                                    progress.setVisibility(View.GONE);
                                    sendBtn.setEnabled(true);
                                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show();
                                    break;
                            }
                        });
            }
        });

        dialog.show();
    }

    private void resetInput(EditText edt, boolean[] isReplyMode, Integer[] replyParentId) {
        edt.setText("");
        edt.setHint("Write a comment...");
        isReplyMode[0] = false;
        replyParentId[0] = null;
    }


    @Override
    public void onPause() {
        super.onPause();

        if (homeAdapter != null && recyclerView != null) {
            homeAdapter.stopAllVideos(recyclerView);
        }

        ExoPlayerManager.stop();
    }


    @Override
    public void onStop() {
        super.onStop();

        if (homeAdapter != null && recyclerView != null) {
            homeAdapter.stopAllVideos(recyclerView);
        }

        ExoPlayerManager.stop();
    }


    @Override
    public void onResume() {
        super.onResume();

        getStories();

        if (homeAdapter == null) return;

        // Always refresh first page on resume so newly uploaded media/posts appear immediately.
        offset = 0;
        isLoadingFeed = false;
        homeAdapter.clearFeed();
        getFeed();

        recyclerView.postDelayed(() -> {

            if (homeAdapter != null) {

                homeAdapter.stopAllVideos(recyclerView);
                autoPlayVideo(recyclerView);

            }

        }, 400);
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (homeAdapter != null && recyclerView != null) {
            homeAdapter.stopAllVideos(recyclerView);
            ExoPlayerManager.release();
        }

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        ExoPlayerManager.release();
    }


    private void autoPlayVideo(RecyclerView recyclerView) {

        LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
        if (lm == null) return;

        int first = lm.findFirstVisibleItemPosition();
        int last = lm.findLastVisibleItemPosition();

        int bestPos = -1;
        int maxVisibleHeight = 0;

        for (int i = first; i <= last; i++) {

            View view = lm.findViewByPosition(i);
            if (view == null) continue;

            int visibleHeight = Math.min(view.getBottom(), recyclerView.getHeight())
                    - Math.max(view.getTop(), 0);

            if (visibleHeight > maxVisibleHeight) {
                maxVisibleHeight = visibleHeight;
                bestPos = i;
            }
        }

        if (bestPos != -1) {

            int viewType = homeAdapter.getItemViewType(bestPos);

            if (viewType == 2 && maxVisibleHeight > recyclerView.getHeight() * 0.60f) {

                int postPos = bestPos - 2;
                homeAdapter.playVideoAt(postPos, recyclerView);

            }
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


