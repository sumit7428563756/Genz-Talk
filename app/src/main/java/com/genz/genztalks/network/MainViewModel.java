package com.genz.genztalks.network;

import android.net.Uri;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.genz.genztalks.model.request.BankRequest;
import com.genz.genztalks.model.request.RechargeRequest;
import com.genz.genztalks.model.request.markChatRequest;
import com.genz.genztalks.model.response.BankDetailsResponse;
import com.genz.genztalks.model.response.BlockResponse;
import com.genz.genztalks.model.response.ChatHistoryResponse;
import com.genz.genztalks.model.response.CommentResponse;
import com.genz.genztalks.model.response.ConversationResponse;
import com.genz.genztalks.model.response.CreateOrderResponse;
import com.genz.genztalks.model.response.CreatePostResponse;
import com.genz.genztalks.model.response.CreateStoryResponse;
import com.genz.genztalks.model.response.DeleteChatResponse;
import com.genz.genztalks.model.response.DeleteConversationResponse;
import com.genz.genztalks.model.response.DeleteNotificationResponse;
import com.genz.genztalks.model.response.DeletePostResponse;
import com.genz.genztalks.model.response.DeleteResponse;
import com.genz.genztalks.model.response.DeleteStoryResponse;
import com.genz.genztalks.model.response.FavApplyResponse;
import com.genz.genztalks.model.response.FollowResponse;
import com.genz.genztalks.model.response.ForgotOtpResponse;
import com.genz.genztalks.model.response.ForgotResponse;
import com.genz.genztalks.model.response.GetCommentResponse;
import com.genz.genztalks.model.response.GetFeedResponse;
import com.genz.genztalks.model.response.GetFollowerResponse;
import com.genz.genztalks.model.response.GetFollowingResponse;
import com.genz.genztalks.model.response.GetRepliesResponse;
import com.genz.genztalks.model.response.GetStoriesResponse;
import com.genz.genztalks.model.response.LikeResponse;
import com.genz.genztalks.model.response.NotificationResponse;
import com.genz.genztalks.model.response.OtpResponse;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.model.response.RechargeResponse;
import com.genz.genztalks.model.response.ReportResponse;
import com.genz.genztalks.model.response.SaveBankResponse;
import com.genz.genztalks.model.response.SaveResponse;
import com.genz.genztalks.model.response.SearchResponse;
import com.genz.genztalks.model.response.SendMessageResponse;
import com.genz.genztalks.model.response.ShareResponse;
import com.genz.genztalks.model.response.SignupResponse;
import com.genz.genztalks.model.response.StoryViewerResponse;
import com.genz.genztalks.model.response.SuggestResponse;
import com.genz.genztalks.model.response.UnblockResponse;
import com.genz.genztalks.model.response.Verify_otpResponse;
import com.genz.genztalks.model.response.ViewStoryResponse;
import com.genz.genztalks.model.response.WithdrawResponse;
import com.genz.genztalks.model.response.balanceResponse;
import com.genz.genztalks.model.response.bundlesResponse;
import com.genz.genztalks.model.response.buyMembershipResponse;
import com.genz.genztalks.model.response.callHistoryResponse;
import com.genz.genztalks.model.response.commentLikeResponse;
import com.genz.genztalks.model.response.countsResponse;
import com.genz.genztalks.model.response.favCreatorResponse;
import com.genz.genztalks.model.response.favResponse;
import com.genz.genztalks.model.response.favSearchResponse;
import com.genz.genztalks.model.response.favStatusResponse;
import com.genz.genztalks.model.response.fcmTokenResponse;
import com.genz.genztalks.model.response.feedbackResponse;
import com.genz.genztalks.model.response.getBlockedResponse;
import com.genz.genztalks.model.response.getReplyResponse;
import com.genz.genztalks.model.response.getSupportResponse;
import com.genz.genztalks.model.response.getWaitlistResponse;
import com.genz.genztalks.model.response.loginResponse;
import com.genz.genztalks.model.response.markCallResponse;
import com.genz.genztalks.model.response.markChatResponse;
import com.genz.genztalks.model.response.markNotificationResponse;
import com.genz.genztalks.model.response.markWaitlistResponse;
import com.genz.genztalks.model.response.membershipResponse;
import com.genz.genztalks.model.response.membershipStatusResponse;
import com.genz.genztalks.model.response.muteResponse;
import com.genz.genztalks.model.response.myMembershipResponse;
import com.genz.genztalks.model.response.noteResponse;
import com.genz.genztalks.model.response.onlineResponse;
import com.genz.genztalks.model.response.pagesResponse;
import com.genz.genztalks.model.response.pauseMembershipResponse;
import com.genz.genztalks.model.response.pinResponse;
import com.genz.genztalks.model.response.postResponse;
import com.genz.genztalks.model.response.replyResponse;
import com.genz.genztalks.model.response.resumeMembershipResponse;
import com.genz.genztalks.model.response.shareProfileResponse;
import com.genz.genztalks.model.response.supportResponse;
import com.genz.genztalks.model.response.toggleResponse;
import com.genz.genztalks.model.response.transactionResponse;
import com.genz.genztalks.model.response.updateProfileResponse;
import com.genz.genztalks.model.response.userPostResponse;
import com.genz.genztalks.model.response.waitlistNotifyResponse;
import com.genz.genztalks.model.response.waitlistResponse;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class MainViewModel extends androidx.lifecycle.ViewModel {

    private final Repository repository;


    @Inject
    public MainViewModel(Repository repository) {
        this.repository = repository;
    }


    //otp for first time Signup
    public LiveData<Resource<OtpResponse>> otp(String mobile) {
        return repository.otp(mobile);
    }


    //Verify Otp First Time Signup
    public LiveData<Resource<Verify_otpResponse>> verifyOtp(String mobile, String otp) {
        return repository.verifyOtp(mobile, otp);
    }

    //SignUp
    public LiveData<Resource<SignupResponse>> signup(String mobile, String fullName, String email, String gender, String password, String userName) {
        return repository.signup(mobile, fullName, userName, email, gender, password);
    }

    //login
    public LiveData<Resource<loginResponse>> login(String mobile, String password) {
        return repository.login(mobile, password);
    }


    //forgot password otp
    public LiveData<Resource<ForgotOtpResponse>> forgot_otp(String mobile) {
        return repository.forgot_otp(mobile);
    }

    //Forgot password
    public LiveData<Resource<ForgotResponse>> forgot(String mobile, String otp, String newPassword, String confirmPassword) {
        return repository.forgot(mobile, otp, newPassword, confirmPassword);
    }

    //get profile
    public LiveData<Resource<ProfileResponse>> getProfile(Integer id) {
        return repository.getProfile(id);
    }


    //get user profile
    public LiveData<Resource<ProfileResponse>> getUserProfile(Integer id) {
        return repository.getUserProfile(id);
    }

    //update Profile
    public LiveData<Resource<updateProfileResponse>> updateProfile(String fullNameStr,
                                                                   String bioStr,
                                                                   String ageStr,
                                                                   String genderStr,
                                                                   boolean isPrivateBool,
                                                                   File avatarFile,
                                                                   File bannerFile) {
        return repository.UpdateProfile(fullNameStr, bioStr, ageStr, genderStr, isPrivateBool, avatarFile, bannerFile);
    }


    //getUserPost
    public LiveData<Resource<userPostResponse>> userPosts(Integer id, int limit, int offset) {
        return repository.userPost(id, limit, offset);
    }

    //single post
    public LiveData<Resource<postResponse>> Posts(Integer id) {
        return repository.Post(id);
    }


    //notifications
    public LiveData<Resource<NotificationResponse>> getNotifications() {
        return repository.getNotifications();
    }

    //delete Notification
    public LiveData<Resource<DeleteNotificationResponse>> deleteNotification(int id) {
        return repository.deleteNotification(id);
    }


    //delete All Notification
    public LiveData<Resource<DeleteNotificationResponse>> deleteAllNotification() {
        return repository.deleteAllNotification();
    }


    //interaction
    public LiveData<Resource<NotificationResponse>> interaction() {
        return repository.interaction();
    }


    //connections
    public LiveData<Resource<NotificationResponse>> connections() {
        return repository.connection();
    }


    //create post
    public LiveData<Resource<CreatePostResponse>> createPost(
            String caption,
            ArrayList<String> type,
            ArrayList<File> files
    ) {

        Log.e("NewPost_API", "🚀 API METHOD CALLED");
        Log.e("NewPost_API", "Caption = " + caption);
        Log.e("NewPost_API", "MediaTypes = " + type);
        Log.e("NewPost_API", "Files = " + files.size());
        return repository.createPost(caption, type, files);
    }


    // create Story
    public LiveData<Resource<CreateStoryResponse>> createStory(
            String type,
            File media) {
        return repository.createStory(type, media);
    }


    //Get Stories
    public LiveData<Resource<GetStoriesResponse>> getStories() {
        return repository.getStories();
    }

    //view story
    public LiveData<Resource<ViewStoryResponse>> viewStory(int storyId) {
        return repository.viewStory(storyId);
    }

    //Story viewers
    public LiveData<Resource<StoryViewerResponse>> StoryViewers(int storyId) {
        return repository.storyViewer(storyId);
    }


    // get Feed
    public LiveData<Resource<GetFeedResponse>> getFeed(int limit, int offset) {
        return repository.getFeed(limit, offset);
    }


    //follow
    public LiveData<Resource<FollowResponse>> follow(Integer followId) {
        return repository.follow(followId);
    }

    //unfollow
    public LiveData<Resource<FollowResponse>> unfollow(Integer followId) {
        return repository.unfollow(followId);
    }

    //follow accept
    public LiveData<Resource<FollowResponse>> followAccept(Integer followId) {
        return repository.follow_Accept(followId);
    }

    //Suggest
    public LiveData<Resource<SuggestResponse>> get_Suggest() {
        return repository.getSuggest();
    }


    //Like post
    public LiveData<Resource<LikeResponse>> Likes(Integer postId) {
        return repository.like(postId);
    }

    //get Followers
    public LiveData<Resource<GetFollowerResponse>> getFollower() {
        return repository.getFollowers();
    }

    //get User Followers
    public LiveData<Resource<GetFollowerResponse>> getUserFollower(Integer userId) {
        return repository.getUserFollowers(userId);
    }


    //get Following
    public LiveData<Resource<GetFollowingResponse>> getFollowing() {
        return repository.getFollowing();
    }

    //get User Following
    public LiveData<Resource<GetFollowingResponse>> getUserFollowing(Integer userId) {
        return repository.userFollowing(userId);
    }

    // get Search
    public LiveData<Resource<SearchResponse>> getSearch(String q, int limit) {
        return repository.getSearch(q, limit);
    }

    //comment
    public LiveData<Resource<CommentResponse>> comment(Integer postId, String content) {
        return repository.Comment(postId, content);
    }

    //reply
    public LiveData<Resource<replyResponse>> reply(Integer postId, String content, Integer parentId) {
        return repository.reply(postId, content,parentId);
    }

    //get Comments
    public LiveData<Resource<GetCommentResponse>> getComments(int postId, int limit, int offset) {
        return repository.getComments(postId, limit, offset);
    }

    //comment-like
    public LiveData<Resource<commentLikeResponse>> commentLike(Integer commentId) {
        return repository.commentLike(commentId);
    }

    //get Replies
    public LiveData<Resource<getReplyResponse>> getReply(Integer commentId) {
        return repository.getReplies(commentId);
    }


    //save
    public LiveData<Resource<SaveResponse>> Save(Integer postId) {
        return repository.Save(postId);
    }

    //share
    public LiveData<Resource<ShareResponse>> Share(Integer postId, Integer receiverId) {
        return repository.Share(postId, receiverId);
    }

    //delete
    public LiveData<Resource<DeleteResponse>> delete() {
        return repository.Delete();
    }

    //delete post
    public LiveData<Resource<DeletePostResponse>> deletePost(Integer postId) {
        return repository.deletePost(postId);
    }

    //delete story
    public LiveData<Resource<DeleteStoryResponse>> deleteStory(Integer storyId) {
        return repository.deleteStory(storyId);
    }

    // get Feed
    public LiveData<Resource<userPostResponse>> getSave(int limit, int offset) {
        return repository.getSave(limit, offset);
    }

    //block
    public LiveData<Resource<BlockResponse>> block(Integer blockId) {
        return repository.Block(blockId);
    }

    //Unblock
    public LiveData<Resource<UnblockResponse>> Unblock(Integer blockId) {
        return repository.Unblock(blockId);
    }

    //report
    public LiveData<Resource<ReportResponse>> Report(int reportId, String reason) {
        return repository.Report(reportId, reason);
    }

    //getBlocked
    public LiveData<Resource<getBlockedResponse>> getBlocked() {
        return repository.getBlocked();
    }

    //conversation list
    public LiveData<Resource<ConversationResponse>> Conversation() {
        return repository.Conversation();
    }

    //send msg
    public LiveData<Resource<SendMessageResponse>> sendMessage(
            int receiverId,
            String content,
            String type,
            Uri mediaUri
    ) {
        return repository.sendMessage(receiverId, content, type, mediaUri);
    }

    //chatHistory
    public LiveData<Resource<ChatHistoryResponse>> chatHistory(Integer id) {
        return repository.chatHistory(id);
    }

    //chat delete
    public LiveData<Resource<DeleteChatResponse>> chatDelete(Integer id) {
        return repository.deleteChat(id);
    }

    //fav requirement
    public LiveData<Resource<favResponse>> favRequirements() {
        return repository.favRequirements();
    }


    //fav apply
    public LiveData<Resource<FavApplyResponse>> favApply(
            String fullName,
            String bio,
            List<String> answers,
            File adharFront,
            File adharBack,
            File selfieVideo
    ) {
        return repository.favApply(
                fullName,
                bio,
                answers,
                adharFront,
                adharBack,
                selfieVideo
        );
    }


    //share profile

    public LiveData<Resource<shareProfileResponse>> shareProfile(int userId) {
        return repository.shareProfile(userId);
    }

    //get creator
    public LiveData<Resource<favCreatorResponse>> getCreator(int limit, int offset) {
        return repository.getCreator(limit, offset);
    }

    //fav status
    public LiveData<Resource<favStatusResponse>> favStatus() {
        return repository.favStatus();
    }

    //online
    public LiveData<Resource<onlineResponse>> online(int userId) {
        return repository.online(userId);
    }

    // get fav Search
    public LiveData<Resource<favSearchResponse>> favSearch(String q, int limit) {
        return repository.favSearch(q, limit);
    }

    //balance
    public LiveData<Resource<balanceResponse>> balance() {
        return repository.balance();
    }


    //bundles
    public LiveData<Resource<bundlesResponse>> bundles() {
        return repository.bundles();
    }


    //transaction
    public LiveData<Resource<transactionResponse>> transactions() {
        return repository.transactions();
    }

    //call history
    public LiveData<Resource<callHistoryResponse>> callHistory() {
        return repository.callHistory();

    }

    //support ticket
    public LiveData<Resource<supportResponse>> supportTicket(
            String subject,
            String description,
            String category,
            Integer callId
    ) {
        return repository.supportTicket(subject, description, category, callId);
    }

    //get support
    public LiveData<Resource<getSupportResponse>> getSupportTickets() {

        return repository.getSupport();

    }

    //toggle
    public LiveData<Resource<toggleResponse>> toggleAvailability(String status) {
        return repository.toggleAvailability(status);
    }

    // get membership
    public LiveData<Resource<membershipResponse>> getMembership() {
        return repository.getMemberShip();
    }


    // get My membership
    public LiveData<Resource<myMembershipResponse>> getMyMembership() {
        return repository.myMembership();
    }


    // pause membership
    public LiveData<Resource<pauseMembershipResponse>> pauseMembership() {
        return repository.pauseMembership();
    }


    // resume membership
    public LiveData<Resource<resumeMembershipResponse>> resumeMembership() {
        return repository.resumeMembership();
    }


    // get status membership
    public LiveData<Resource<membershipStatusResponse>> membershipStatus() {
        return repository.membershipStatus();
    }

    //toggle
    public LiveData<Resource<buyMembershipResponse>> buyMembership(int bundleId) {
        return repository.buyMembership(bundleId);
    }

    //get waitlist
    public LiveData<Resource<getWaitlistResponse>> getWaitlist() {
        return repository.getWaitlist();
    }

    //feedback
    public LiveData<Resource<feedbackResponse>> sendFeedback(int favId, String message, int rating) {

        return repository.sendFeedback(favId, message, rating);

    }

    //call note
    public LiveData<Resource<noteResponse>> addCallNote(int otherUserId, int callId, String note) {
        return repository.addCallNote(otherUserId, callId, note);
    }

    //waitlist
    public LiveData<Resource<waitlistResponse>> joinWaitlist(int creatorId) {
        return repository.addToWaitlist(creatorId);
    }

    //waitlist_Notify
    public LiveData<Resource<waitlistNotifyResponse>> waitlistNotify(int userId) {
        return repository.waitlistNotify(userId);
    }


    //get pages
    public LiveData<Resource<pagesResponse>> pages(String slug) {
        return repository.pages(slug);
    }


    //unread counts
    public LiveData<Resource<countsResponse>> getUnreadCounts() {
        return repository.unreadCounts();
    }


    public LiveData<Resource<markChatResponse>> markChat(Integer chatId) {
        return repository.markChat(chatId);
    }

    // MARK CALL
    public LiveData<Resource<markCallResponse>> markCall() {
        return repository.markCall();
    }

    // MARK NOTIFICATION
    public LiveData<Resource<markNotificationResponse>> markNotification() {
        return repository.markNotification();
    }


    // MARK WAITLIST
    public LiveData<Resource<markWaitlistResponse>> markWaitlist() {
        return repository.markWaitlist();
    }

    // fcm token
    public LiveData<Resource<fcmTokenResponse>> fcmToken(String fcmToken) {
        return repository.fcmToken(fcmToken);
    }


        public LiveData<Resource<CreateOrderResponse>> createOrder(
                String amount,
                String apiKey,
                String apiSecret
        ) {
            return repository.createOrder(amount, apiKey, apiSecret);
        }


    public LiveData<Resource<RechargeResponse>> rechargeWallet(RechargeRequest request) {
        return repository.rechargeWallet(request);
    }


    public LiveData<Resource<DeleteConversationResponse>> deleteConversation(int partnerId) {
        return repository.deleteConversation(partnerId);
    }


    // pinned
    public LiveData<Resource<pinResponse>> pinned(int partnerId) {
        return repository.pinned(partnerId);
    }


    // Unpinned
    public LiveData<Resource<pinResponse>> unpinned(int partnerId) {
        return repository.unpinned(partnerId);
    }


    // mute
    public LiveData<Resource<muteResponse>> mute(int partnerId) {
        return repository.mute(partnerId);
    }


    // unmute
    public LiveData<Resource<muteResponse>> unmute(int partnerId) {
        return repository.unmute(partnerId);
    }

    public LiveData<Resource<SaveBankResponse>> saveBank(BankRequest request) {
        return repository.saveBank(request);
    }

    public LiveData<Resource<BankDetailsResponse>> getBankDetails() {
        return repository.getBankDetails();
    }

    public LiveData<Resource<WithdrawResponse>> withdraw(int amount) {
        return repository.withdraw(amount);
    }



    private MutableLiveData<Boolean> membershipTrigger = new MutableLiveData<>();

    public LiveData<Resource<myMembershipResponse>> myMembership() {
        return Transformations.switchMap(membershipTrigger, value -> {
            return repository.myMembership();
        });
    }

    public void refreshMyMembership() {
        membershipTrigger.setValue(true);
    }


}
