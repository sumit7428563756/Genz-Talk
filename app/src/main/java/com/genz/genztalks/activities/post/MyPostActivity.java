package com.genz.genztalks.activities.post;


import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.genz.genztalks.R;
import com.genz.genztalks.adapter.CommentAdapter;
import com.genz.genztalks.adapter.ConversationAdapter;
import com.genz.genztalks.adapter.PostAdapter;
import com.genz.genztalks.adapter.ShareUserAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.helper.CommentItem;
import com.genz.genztalks.model.data.conversationData;
import com.genz.genztalks.model.data.feedData;
import com.genz.genztalks.model.data.followerData;
import com.genz.genztalks.model.data.followingData;
import com.genz.genztalks.model.data.getCommentData;
import com.genz.genztalks.model.data.postData;
import com.genz.genztalks.model.data.replyData;
import com.genz.genztalks.model.data.userLoginData;
import com.genz.genztalks.model.response.CommentResponse;
import com.genz.genztalks.model.response.LikeResponse;
import com.genz.genztalks.model.response.SaveResponse;
import com.genz.genztalks.model.response.userPostResponse;
import com.genz.genztalks.network.ApiConstants;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.network.Resource;
import com.genz.genztalks.utils.SharedPref;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MyPostActivity extends BaseActivity {

    private ImageView back;

    private TextView text;

    private ProgressBar progressBar;

    private RecyclerView recyclerView;

    private MainViewModel viewModel;



    private int clickedPosition = -1;
    private postData clickedModel = null;


    private int selectedPostId = -1;

    private PostAdapter postAdapter;


    private  View postShimmer;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mypost);
        setStatusBar(Color.BLACK);
        getWindow().setNavigationBarColor(android.graphics.Color.BLACK);

        back = findViewById(R.id.postBack);
        text = findViewById(R.id.postTxt);
        recyclerView = findViewById(R.id.postRecycler);
        progressBar = findViewById(R.id.mypostProgress);
        postShimmer = findViewById(R.id.postShimmer);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        if (getIntent() != null && getIntent().hasExtra("POST_ID")) {
            selectedPostId = getIntent().getIntExtra("POST_ID", -1);
        }

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        postAdapter = new PostAdapter(
                (model, position) -> {
                    clickedModel = model;
                    clickedPosition = position;
                    likes();
                },
                (model, position) -> {
                    openCommentSheet(model, position);
                },
                (model, position) -> {
                    clickedModel = model;
                    clickedPosition = position;
                    Save();
                },
                new PostAdapter.OnPostOptionClickListener() {
                    @Override
                    public void onSaveUnsave(postData model, int position) {
                        clickedModel = model;
                        clickedPosition = position;
                        Save(); // same API for save/unsave
                    }

                    @Override
                    public void onDelete(postData model, int position) {
                        deletePost(model, position);
                    }
                },
                (model, position) -> {
                    openShareBottomSheet(model, position);
                }

        );




        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        recyclerView.setAdapter(postAdapter);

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
                        postAdapter.playVideoAt(bestPos, recyclerView);
                    }
                }
            }
        });




        getUserPost();
    }

    @Override
    protected void onPause() {
        super.onPause();
        postAdapter.stopCurrentVideo(recyclerView);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        postAdapter.stopCurrentVideo(recyclerView);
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


    private void showPostShimmer() {
        if (postShimmer.getVisibility() != View.VISIBLE) {
            postShimmer.setVisibility(View.VISIBLE);
            startShimmer(postShimmer);
        }
    }

    private void hidePostShimmer() {
        stopShimmer(postShimmer);
        postShimmer.setVisibility(View.GONE);
    }

    public void getUserPost() {
        userLoginData user = SharedPref.getInstance(MyPostActivity.this).getUser();
        int userId = user.getId();
        int limit = 20;
        int offset = 0;
        viewModel.userPosts(userId, limit, offset).observe(this, postResponseResource -> {
            if (postResponseResource == null) return;

            switch (postResponseResource.status) {

                case LOADING:
                   showPostShimmer();
                    break;

                case SUCCESS:
                    hidePostShimmer();

                    userPostResponse response = postResponseResource.data;
                    if (response != null && response.getUserPost() != null) {

                        List<postData> postList = response.getUserPost();



                        // show all posts
                        postAdapter.setPostList(postList);

                        // scroll to clicked post id
                        if (selectedPostId != -1) {

                            int targetPosition = -1;

                            for (int i = 0; i < postList.size(); i++) {
                                if (postList.get(i).getId() == selectedPostId) {
                                    targetPosition = i;
                                    break;
                                }
                            }

                            final int finalTargetPosition = targetPosition;

                            recyclerView.post(() -> {
                                LinearLayoutManager lm = (LinearLayoutManager) recyclerView.getLayoutManager();
                                if (lm != null) {
                                    lm.scrollToPositionWithOffset(finalTargetPosition, 0);
                                }

                                recyclerView.postDelayed(() -> {
                                    autoPlayVideo(recyclerView);
                                }, 500);
                            });
                        }
                    }
                    break;

                case ERROR:
                   hidePostShimmer();
                    Toast.makeText(this, postResponseResource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void deletePost(postData model, int position) {

        viewModel.deletePost(model.getId()).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case LOADING:
                    Toast.makeText(this, "Deleting...", Toast.LENGTH_SHORT).show();
                    break;

                case SUCCESS:
                    Toast.makeText(this, "Post deleted", Toast.LENGTH_SHORT).show();

                    // remove from adapter list
                    postAdapter.removePost(position);
                    break;

                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void likes() {

        if (clickedModel == null) return;

        int oldLike = clickedModel.getIsLiked() != null ? clickedModel.getIsLiked() : 0;
        int oldCount = clickedModel.getLikesCount();

        viewModel.Likes(clickedModel.getId()).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:

                    LikeResponse response = resource.data;

                    if (response != null && response.getIsLiked() != null) {

                        boolean serverLiked = response.getIsLiked();

                        // Only sync UI state (DO NOT increase/decrease again)
                        clickedModel.setIsLiked(serverLiked ? 1 : 0);

                        // Ensure count matches properly
                        if (serverLiked && oldLike == 0) {
                            clickedModel.setLikesCount(oldCount + 1);
                        }
                        else if (!serverLiked && oldLike == 1) {
                            clickedModel.setLikesCount(Math.max(0, oldCount - 1));
                        }
                        else {
                            clickedModel.setLikesCount(oldCount);
                        }

                        postAdapter.notifyItemChanged(clickedPosition);
                    }
                    break;

                case ERROR:

                    clickedModel.setIsLiked(oldLike);
                    clickedModel.setLikesCount(oldCount);

                    postAdapter.notifyItemChanged(clickedPosition);

                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    //save
    private void Save() {

        if (clickedModel == null) return;

        viewModel.Save(clickedModel.getId()).observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:

                    SaveResponse response = resource.data;

                    if (response != null) {

                        boolean serverSaved = response.isSaved();

                        clickedModel.setIsSaved(serverSaved ? 1 : 0);

                        if(serverSaved){
                            clickedModel.setSavedCount(clickedModel.getSavedCount() + 1);
                        }else{
                            clickedModel.setSavedCount(Math.max(0, clickedModel.getSavedCount() - 1));
                        }

                        postAdapter.notifyItemChanged(clickedPosition);
                    }
                    break;

                case ERROR:
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }


    private void openShareBottomSheet(postData model, int position) {

        BottomSheetDialog dialog = new BottomSheetDialog(this);

        View view = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_share, null, false);

        RecyclerView recyclerView = view.findViewById(R.id.shareRecycler);
        ProgressBar progressBar = view.findViewById(R.id.Progressbar);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 3));

        List<Integer> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<String> profiles = new ArrayList<>();

        Set<Integer> uniqueIds = new HashSet<>();

        ShareUserAdapter adapter =
                new ShareUserAdapter(this, ids, names, profiles, userId -> {


                    sharePostToUser(model, position, userId);
                    dialog.dismiss();
                });

        recyclerView.setAdapter(adapter);

        progressBar.setVisibility(View.VISIBLE);


        viewModel.getFollower().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:

                    if (resource.data != null && resource.data.getFollowers() != null) {

                        for (followerData f : resource.data.getFollowers()) {

                            if (!uniqueIds.contains(f.getId())) {

                                uniqueIds.add(f.getId());

                                ids.add(f.getId());
                                names.add(f.getFullName());
                                profiles.add(ApiConstants.IMAGE_BASE_URL + f.getAvatarUrl());
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }
                    progressBar.setVisibility(View.GONE);
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;
            }
        });

        viewModel.getFollowing().observe(this, resource -> {

            if (resource == null) return;

            switch (resource.status) {

                case SUCCESS:

                    if (resource.data != null && resource.data.getFollowing() != null) {

                        for (followingData f : resource.data.getFollowing()) {

                            if (!uniqueIds.contains(f.getId())) {

                                uniqueIds.add(f.getId());

                                ids.add(f.getId());
                                names.add(f.getFullName());
                                profiles.add(ApiConstants.IMAGE_BASE_URL + f.getAvatarUrl());
                            }
                        }

                        adapter.notifyDataSetChanged();
                    }
                    progressBar.setVisibility(View.GONE);
                    break;

                case ERROR:
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;

                case LOADING:
                    progressBar.setVisibility(View.VISIBLE);
                    break;
            }
        });

        dialog.setContentView(view);
        dialog.show();
    }

    private void sharePostToUser(postData model, int position, int receiverId) {

        viewModel.Share(model.getId(), receiverId)
                .observe(this, resource -> {

                    if (resource == null) return;

                    if (resource.status == Resource.Status.SUCCESS) {

                        // Update count safely
                        model.setSharesCount(
                                model.getSharesCount() + 1
                        );

                        postAdapter.notifyItemChanged(position);

                        Toast.makeText(this,
                                "Post Shared Successfully",
                                Toast.LENGTH_SHORT).show();
                    }

                    if (resource.status == Resource.Status.ERROR) {
                        Toast.makeText(this,
                                resource.message,
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }




    private void openCommentSheet(postData model, int position) {

        final Integer[] replyParentId = {null};
        final boolean[] isReplyMode = {false};

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_comment, null);
        dialog.setContentView(view);

        EditText commentEdt = view.findViewById(R.id.commentEdt);
        FrameLayout sendBtn = view.findViewById(R.id.layoutSend);
        ProgressBar progress = view.findViewById(R.id.commentProgress);

        RecyclerView commentRecycler = view.findViewById(R.id.commentRecycler);
        commentRecycler.setLayoutManager(new LinearLayoutManager(this));

        final CommentAdapter[] adapter = new CommentAdapter[1];

        adapter[0] = new CommentAdapter(this, new CommentAdapter.CommentActionListener() {


            @Override
            public void onLikeClick(int position, Object model) {

                boolean currentState;

                if (model instanceof getCommentData) {

                    getCommentData m = (getCommentData) model;
                    if (m.getId() == null) return;

                    currentState = m.getIsLiked() != null && m.getIsLiked() == 1;

                    adapter[0].updateLike(position, !currentState);

                    viewModel.commentLike(m.getId()).observe(MyPostActivity.this, res -> {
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

                    viewModel.commentLike(m.getId()).observe(MyPostActivity.this, res -> {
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
                } else {
                    replyParentId[0] = ((replyData) model).getParentId();
                    commentEdt.setHint("Reply to " + ((replyData) model).getFullName());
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

                    viewModel.getReply(commentId).observe(MyPostActivity.this, r -> {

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


        viewModel.getComments(model.getId(), 20, 0).observe(this, resource -> {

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

                            viewModel.getReply(commentId).observe(this, r -> {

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
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }
        });


        sendBtn.setOnClickListener(v -> {

            String text = commentEdt.getText().toString().trim();

            if (text.isEmpty()) {
                Toast.makeText(this, "Enter comment", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isReplyMode[0] && replyParentId[0] != null) {

                viewModel.reply(model.getId(), text, replyParentId[0])
                        .observe(this, response -> {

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
                                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
                                    break;
                            }
                        });

            } else {

                viewModel.comment(model.getId(), text)
                        .observe(this, response -> {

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
                                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show();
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

        if (bestPos != -1 && maxVisibleHeight > recyclerView.getHeight() * 0.60f) {
            postAdapter.playVideoAt(bestPos, recyclerView);
        }
    }




}
