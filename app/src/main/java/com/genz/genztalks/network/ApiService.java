package com.genz.genztalks.network;

import com.genz.genztalks.model.request.AcceptRequest;
import com.genz.genztalks.model.request.BankRequest;
import com.genz.genztalks.model.request.ConversationDeleteRequest;
import com.genz.genztalks.model.request.CreateOrderRequest;
import com.genz.genztalks.model.request.FollowRequest;
import com.genz.genztalks.model.request.ForgotRequest;
import com.genz.genztalks.model.request.Forgot_OtpRequest;
import com.genz.genztalks.model.request.LoginRequest;
import com.genz.genztalks.model.request.OtpRequest;
import com.genz.genztalks.model.request.RechargeRequest;
import com.genz.genztalks.model.request.SendMessageRequest;
import com.genz.genztalks.model.request.ShareRequest;
import com.genz.genztalks.model.request.SignupRequest;
import com.genz.genztalks.model.request.UnblockRequest;
import com.genz.genztalks.model.request.Verify_otpRequest;
import com.genz.genztalks.model.request.WithdrawRequest;
import com.genz.genztalks.model.request.blockRequest;
import com.genz.genztalks.model.request.commentRequest;
import com.genz.genztalks.model.request.feedbackRequest;
import com.genz.genztalks.model.request.markChatRequest;
import com.genz.genztalks.model.request.memberRequest;
import com.genz.genztalks.model.request.muteRequest;
import com.genz.genztalks.model.request.noteRequest;
import com.genz.genztalks.model.request.pinRequest;
import com.genz.genztalks.model.request.reportRequest;
import com.genz.genztalks.model.request.supportRequest;
import com.genz.genztalks.model.request.toggleRequest;
import com.genz.genztalks.model.request.tokenRequest;
import com.genz.genztalks.model.request.waitlistNotifyRequest;
import com.genz.genztalks.model.request.waitlistRequest;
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
import com.genz.genztalks.model.response.buyBundlesResponse;
import com.genz.genztalks.model.response.buyCoinsResponse;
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

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {


    //otp
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.OTP)
    Call<OtpResponse> otp(@Body OtpRequest request);


    //verify otp
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.VERIFY_OTP)
    Call<Verify_otpResponse> verify_otp(@Body Verify_otpRequest request);


    //signup
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.SIGNUP)
    Call<SignupResponse> signup(@Body SignupRequest request);

    //login
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.LOGIN)
    Call<loginResponse> login(@Body LoginRequest request);


    //forgot otp
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.FORGOT_OTP)
    Call<ForgotOtpResponse> forgot_otp(@Body Forgot_OtpRequest request);

    //Forgot password
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.FORGOT_PASSWORD)
    Call<ForgotResponse> forgot_password(
            @Body ForgotRequest request);


    //get profile
    @GET(ApiConstants.GET_PROFILE)
    Call<ProfileResponse> get_profile(
            @Header("Authorization") String token,
            @Query("id") Integer id
    );

    //get UserProfile
    @GET(ApiConstants.GET_USER_PROFILE)
    Call<ProfileResponse> get_User_Profile(
            @Header("Authorization") String token,
            @Path("id") Integer id
    );


    //Update profile
    @Multipart
    @PATCH(ApiConstants.UPDATE_PROFILE)
    Call<updateProfileResponse> updateProfile(
            @Header("Authorization") String token,

            @Part("full_name") RequestBody fullName,
            @Part("bio") RequestBody bio,
            @Part("age") RequestBody age,
            @Part("gender") RequestBody gender,
            @Part("is_private") RequestBody isPrivate,
            @Part MultipartBody.Part avatar,
            @Part MultipartBody.Part banner
    );


    //user Post
    @GET(ApiConstants.USER_POST)
    Call<userPostResponse> user_post(
            @Header("Authorization") String token,
            @Path("id") Integer id,
            @Query("limit") Integer limit,
            @Query("offset") Integer offset
    );


    //single post
    @GET(ApiConstants.SINGLE_POST)
    Call<postResponse> post(
            @Header("Authorization") String token,
            @Path("post_id") Integer postId
    );

    //notification
    @GET(ApiConstants.GET_NOTIFICATIONS)
    Call<NotificationResponse> get_notifications(
            @Header("Authorization") String token
    );


    //create Post
    @Multipart
    @POST(ApiConstants.CREATE_POST)
    Call<CreatePostResponse> createPost(
            @Header("Authorization") String token,
            @Part List<MultipartBody.Part> media,
            @Part("caption") RequestBody caption,
            @Part List<MultipartBody.Part> type
    );

    //create Story
    @Multipart
    @POST(ApiConstants.CREATE_STORY)
    Call<CreateStoryResponse> createStory(
            @Header("Authorization") String token,
            @Part("type") RequestBody type,
            @Part MultipartBody.Part media
    );


    //get Stories
    @GET(ApiConstants.GET_STORIES)
    Call<GetStoriesResponse> get_Stories(
            @Header("Authorization") String token
    );


    // get feed
    @GET(ApiConstants.GET_FEED)
    Call<GetFeedResponse> get_Feed(
            @Header("Authorization") String token,
            @Query("limit") Integer limit,
            @Query("offset") Integer offset
    );

    // follow
    @POST(ApiConstants.FOLLOW)
    Call<FollowResponse> follow(
            @Header("Authorization") String token,
            @Body FollowRequest request
    );

    //unfollow
    @POST(ApiConstants.UNFOLLOW)
    Call<FollowResponse> unfollow(
            @Header("Authorization") String token,
            @Body FollowRequest request
    );

    //follow Accept
    @POST(ApiConstants.FOLLOW_ACCEPT)
    Call<FollowResponse> followAccept(
            @Header("Authorization") String token,
            @Body AcceptRequest request
    );


    //suggest
    @GET(ApiConstants.SUGGEST)
    Call<SuggestResponse> get_Suggest(
            @Header("Authorization") String token
    );

    // like
    @POST(ApiConstants.LIKE)
    Call<LikeResponse> Like(
            @Header("Authorization") String token,
            @Path("post_id") int postId
    );

    //viewStory
    @POST(ApiConstants.VIEW_STORIES)
    Call<ViewStoryResponse> View_Story(
            @Header("Authorization") String token,
            @Path("story_id") int storyId
    );

    //viewer Story
    @GET(ApiConstants.GET_STORIES_VIEWERS)
    Call<StoryViewerResponse> storyViewers(
            @Header("Authorization") String token,
            @Path("story_id") int storyId
    );

    //get Followers
    @GET(ApiConstants.FOLLOWERS)
    Call<GetFollowerResponse> get_Followers(
            @Header("Authorization") String token
    );

    //get User Followers
    @GET(ApiConstants.USER_FOLLOWERS)
    Call<GetFollowerResponse> user_Followers(
            @Header("Authorization") String token,
            @Path("id") int userId
    );


    //get Following
    @GET(ApiConstants.FOLLOWING)
    Call<GetFollowingResponse> get_Following(
            @Header("Authorization") String token
    );

    //get User Followers
    @GET(ApiConstants.USER_FOLLOWING)
    Call<GetFollowingResponse> user_Following(
            @Header("Authorization") String token,
            @Path("id") int userId
    );

    //search
    @GET(ApiConstants.SEARCH)
    Call<SearchResponse> get_Search(
            @Header("Authorization") String token,
            @Query("q") String q,
            @Query("limit") Integer limit

    );

    //comment
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.COMMENT)
    Call<CommentResponse> comment(
            @Header("Authorization") String token,
            @Path("post_id") int postId,
            @Body commentRequest content
    );


    //comment
    @Headers("Content-Type: application/json")
    @POST(ApiConstants.COMMENT)
    Call<replyResponse> reply(
            @Header("Authorization") String token,
            @Path("post_id") int postId,
            @Body commentRequest content
    );

    //get comments
    @GET(ApiConstants.GET_COMMENT)
    Call<GetCommentResponse> get_Comment(
            @Header("Authorization") String token,
            @Path("post_id") int postId,
            @Query("limit") Integer limit,
            @Query("offset") Integer offset
    );

    //Comment_like
    @POST(ApiConstants.Like_COMMENT)
    Call<commentLikeResponse> commentLike(
            @Header("Authorization") String token,
            @Path("comment_id") int commentId
    );

    //get Reply
    @GET(ApiConstants.GET_REPLY)
    Call<getReplyResponse> getReply(
            @Header("Authorization") String token,
            @Path("comment_id") int commentId
    );




    //get replies
    @GET(ApiConstants.GET_REPLIES)
    Call<GetRepliesResponse> get_Replies(
            @Header("Authorization") String token,
            @Path("comment_id") int commentId
    );

    //save
    @POST(ApiConstants.SAVE)
    Call<SaveResponse> Save(
            @Header("Authorization") String token,
            @Path("post_id") int postId
    );

    //share
    @POST(ApiConstants.SHARE)
    Call<ShareResponse> Share(
            @Header("Authorization") String token,
            @Path("post_id") int postId,
            @Body ShareRequest request
    );

    //notification Interaction
    @GET(ApiConstants.GET_NOTIFICATIONS)
    Call<NotificationResponse> noti_Interaction(
            @Header("Authorization") String token,
            @Query("type") String type
    );


    //notification Connections
    @GET(ApiConstants.GET_NOTIFICATIONS)
    Call<NotificationResponse> noti_Connections(
            @Header("Authorization") String token,
            @Query("type") String type
    );

    // delete notification
    @DELETE(ApiConstants.DELETE_NOTIFICATIONS)
    Call<DeleteNotificationResponse> delete_Notification(
            @Header("Authorization") String token,
            @Path("id") int Id
    );


    // delete all notification
    @DELETE(ApiConstants.DELETE_ALL_NOTIFICATIONS)
    Call<DeleteNotificationResponse> delete_all_Notification(
            @Header("Authorization") String token
    );


    //delete account
    @DELETE(ApiConstants.DELETE)
    Call<DeleteResponse> Delete(
            @Header("Authorization") String token
    );

    //delete post
    @DELETE(ApiConstants.DELETE_POST)
    Call<DeletePostResponse> delete_Post(
            @Header("Authorization") String token,
            @Path("post_id") int postId
    );


    //delete story
    @DELETE(ApiConstants.DELETE_STORY)
    Call<DeleteStoryResponse> delete_Story(
            @Header("Authorization") String token,
            @Path("story_id") int storyId
    );

    //get save
    @GET(ApiConstants.GET_SAVE)
    Call<userPostResponse> get_Save(
            @Header("Authorization") String token,
            @Query("limit") Integer limit,
            @Query("offset") Integer offset
    );

    //Block
    @POST(ApiConstants.BLOCK)
    Call<BlockResponse> Block(
            @Header("Authorization") String token,
            @Body blockRequest blockRequest
    );

    //unblock
    @POST(ApiConstants.UNBLOCK)
    Call<UnblockResponse> Unblock(
            @Header("Authorization") String token,
            @Body UnblockRequest unblockRequest
    );

    //report
    @POST(ApiConstants.REPORT)
    Call<ReportResponse> Report(
            @Header("Authorization") String token,
            @Body reportRequest reportRequest
    );

    //get blocked
    @GET(ApiConstants.GET_BLOCKED)
    Call<getBlockedResponse> getBlocked(
            @Header("Authorization") String token
    );

    //Conversation list
    @GET(ApiConstants.CONVERSATION_LIST)
    Call<ConversationResponse> ConversationList(
            @Header("Authorization") String token
    );

    //send msg
    @Multipart
    @POST(ApiConstants.SEND_MSG)
    Call<SendMessageResponse> sendMessage(
            @Header("Authorization") String token,
            @Part("receiver_id") RequestBody receiverId,
            @Part("content") RequestBody content,
            @Part("type") RequestBody type,
            @Part MultipartBody.Part file
    );

    //chat History
    @GET(ApiConstants.CHAT_HISTORY)
    Call<ChatHistoryResponse> chatHistory(
            @Header("Authorization") String token,
            @Path("other_id") int otherId
    );

    //chat delete
    @DELETE(ApiConstants.CHAT_DELETE)
    Call<DeleteChatResponse> deleteChat(
            @Header("Authorization") String token,
            @Path("message_id") int messageId
    );

    //fav requirements
    @GET(ApiConstants.FAV_REQUIREMENTS)
    Call<favResponse> favRequirement    (
            @Header("Authorization") String token
    );

    @GET(ApiConstants.FAV_STATUS)
    Call<favStatusResponse> favStatus   (
            @Header("Authorization") String token
    );


    @Multipart
    @POST(ApiConstants.FAV_APPLY)
    Call<FavApplyResponse> favApply(
            @Header("Authorization") String token,
            @Part("full_name") RequestBody fullName,
            @Part("bio") RequestBody bio,
            @Part("answers") RequestBody answers,
            @Part MultipartBody.Part adharFront,
            @Part MultipartBody.Part adharBack,
            @Part MultipartBody.Part selfieVideo
    );


    //share profile
    @GET(ApiConstants.SHARE_PROFILE)
    Call<shareProfileResponse> shareProfile  (
            @Header("Authorization") String token,
            @Path("id") int userId
    );

    @GET(ApiConstants.GET_CREATOR)
    Call<favCreatorResponse> favCreator   (
            @Header("Authorization") String token,
            @Query("limit") Integer limit,
            @Query("offset") Integer offset
    );

    //online
    @GET(ApiConstants.ONLINE)
    Call<onlineResponse> online  (
            @Header("Authorization") String token,
            @Path("userId") int userId
    );

    //search fav
    @GET(ApiConstants.SEARCH_FAV)
    Call<favSearchResponse> favSearch  (
            @Header("Authorization") String token,
            @Query("q") String q,
            @Query("limit") Integer limit
    );


    //balance
    @GET(ApiConstants.BALANCE)
    Call<balanceResponse> balance  (
            @Header("Authorization") String token
    );

    //buy coins
    @POST(ApiConstants.BUY_COINS)
    Call<buyCoinsResponse> buyCoins(
            @Header("Authorization") String token,
            @Body reportRequest reportRequest
    );


    @GET(ApiConstants.LIST_BUNDLES)
    Call<bundlesResponse> bundles  (
            @Header("Authorization") String token
    );


    //buy coins
    @POST(ApiConstants.BUY_BUNDLES)
    Call<buyBundlesResponse> buyBundles(
            @Header("Authorization") String token,
            @Body reportRequest reportRequest
    );

    //transaction
    @GET(ApiConstants.TRANSACTIONS)
    Call<transactionResponse> transaction  (
            @Header("Authorization") String token
    );


    //call history
    @GET(ApiConstants.CALL_HISTORY)
    Call<callHistoryResponse> call_history  (
            @Header("Authorization") String token
    );


    //get Support
    @GET(ApiConstants.SUPPORT)
    Call<getSupportResponse> getSupport(
            @Header("Authorization") String token
    );

    //Support
    @POST(ApiConstants.SUPPORT)
    Call<supportResponse> supportTicket(
            @Header("Authorization") String token,
            @Body supportRequest supportRequest
    );


    //Support
    @POST(ApiConstants.TOGGLE)
    Call<toggleResponse> toggle(
            @Header("Authorization") String token,
            @Body toggleRequest toggleRequest
    );


    //get Membership
    @GET(ApiConstants.MEMBERSHIP)
    Call<membershipResponse> getMembership (
            @Header("Authorization") String token
    );


    //membership status
    @GET(ApiConstants.STATUS_MEMBERSHIP)
    Call<membershipStatusResponse> membershipStatus (
            @Header("Authorization") String token
    );



    //my membership
    @GET(ApiConstants.MY_MEMBERSHIP)
    Call<myMembershipResponse> myMembership (
            @Header("Authorization") String token
    );

    //buy membership
    @POST(ApiConstants.BUY_MEMBERSHIP)
    Call<buyMembershipResponse> buyMembership(
            @Header("Authorization") String token,
            @Body memberRequest memberRequest
    );


    //pause membership
    @POST(ApiConstants.PAUSE_MEMBERSHIP)
    Call<pauseMembershipResponse> pauseMembership(
            @Header("Authorization") String token
    );


    //Resume membership
    @POST(ApiConstants.RESUME_MEMBERSHIP)
    Call<resumeMembershipResponse> resumeMembership(
            @Header("Authorization") String token
    );


    //waitlist
    @POST(ApiConstants.WAITLIST)
    Call<waitlistResponse> waitList(
            @Header("Authorization") String token,
            @Body waitlistRequest waitlistRequest
    );


    //GET WAITLIST
    @GET(ApiConstants.GET_WAITLIST)
    Call<getWaitlistResponse> getWaitlist (
            @Header("Authorization") String token
    );


    //FEEDBACK
    @POST(ApiConstants.FEEDBACK)
    Call<feedbackResponse> feedback(
            @Header("Authorization") String token,
            @Body feedbackRequest feedbackRequest
    );


    //call note
    @POST(ApiConstants.NOTE)
    Call<noteResponse> note(
            @Header("Authorization") String token,
            @Body noteRequest noteRequest
    );

    //waitlist notify
    @POST(ApiConstants.WAITLIST_NOTIFY)
    Call<waitlistNotifyResponse> waitlistNotify(
            @Header("Authorization") String token,
            @Body waitlistNotifyRequest waitlistNotifyRequest
    );

    //pages
    @GET(ApiConstants.PAGES)
    Call<pagesResponse> pages (
            @Header("Authorization") String token,
            @Path("slug") String slug
    );

    //get unread counts
    @GET(ApiConstants.UNREAD_COUNTS)
    Call<countsResponse> unreadCounts (
            @Header("Authorization") String token
    );

    //chat mark
    @POST(ApiConstants.MARK_CHAT)
    Call<markChatResponse> markChat(
            @Header("Authorization") String token,
            @Body markChatRequest markChatRequest
    );


    //call mark
    @POST(ApiConstants.MARK_CALL)
    Call<markCallResponse> markCall(
            @Header("Authorization") String token
    );


    //waitlist mark
    @POST(ApiConstants.MARK_WAITLIST)
    Call<markWaitlistResponse> markWaitlist(
            @Header("Authorization") String token
    );


    //notification mark
    @PATCH(ApiConstants.MARK_NOTIFICATION)
    Call<markNotificationResponse> markNotification(
            @Header("Authorization") String token
    );

    //fetch token
    @PATCH(ApiConstants.FETCH_TOKEN)
    Call<fcmTokenResponse> fcmToken(
            @Header("Authorization") String token,
            @Body tokenRequest tokenRequest
    );


    //create order
    @POST(ApiConstants.CREATE_ORDER)
    Call<CreateOrderResponse> createOrder(
            @Header("Authorization") String token,
            @Body CreateOrderRequest request
    );


    //wallet Recharge
    @POST(ApiConstants.WALLET_RECHARGE)
    Call<RechargeResponse> recharge(
            @Header("Authorization") String token,
            @Body RechargeRequest request
    );

    //delete conversation
    @POST(ApiConstants.DELETE_CONVERSATION)
    Call<DeleteConversationResponse> deleteConversation(
            @Header("Authorization") String token,
            @Body ConversationDeleteRequest request
    );


    //pinned
    @POST(ApiConstants.PINNED)
    Call<pinResponse> pinned(
            @Header("Authorization") String token,
            @Body pinRequest request
    );


    //Unpinned
    @POST(ApiConstants.UNPINNED)
    Call<pinResponse> unpinned(
            @Header("Authorization") String token,
            @Body pinRequest request
    );


    //muted
    @POST(ApiConstants.MUTE)
    Call<muteResponse> mute(
            @Header("Authorization") String token,
            @Body muteRequest request
    );


    //Unmuted
    @POST(ApiConstants.UNMUTE)
    Call<muteResponse> unmute(
            @Header("Authorization") String token,
            @Body muteRequest request
    );


    //BANK-DETAILS
    @POST(ApiConstants.BANK_DETAILS)
    Call<SaveBankResponse> bankDetails(
            @Header("Authorization") String token,
            @Body BankRequest request
    );

    //get save bank details
    @GET(ApiConstants.SAVE_BANK)
    Call<BankDetailsResponse> saveBank (
            @Header("Authorization") String token
    );

    //WithDraw
    @POST(ApiConstants.WITHDRAW)
    Call<WithdrawResponse> withdraw(
            @Header("Authorization") String token,
            @Body WithdrawRequest request
    );





}
