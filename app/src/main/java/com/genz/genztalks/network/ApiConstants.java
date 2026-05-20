package com.genz.genztalks.network;

public final class ApiConstants {

    //Base Urls
    public static final String BASE_URL = "https://genztalkapp.com/api/v1/";

    public static final String IMAGE_BASE_URL = "https://genztalkapp.com/";

    private final String SOCKET_URL = "https://genztalkapp.com";

    //Auth
    public static final String OTP = "auth/signup/request-otp";
    public static final String VERIFY_OTP = "auth/signup/verify-otp";

    public static final String SIGNUP = "auth/signup/complete";
    public static final String LOGIN = "auth/login-password";

    public static final String FORGOT_OTP = "auth/forgot-password/request-otp";
    public static final String FORGOT_PASSWORD = "auth/forgot-password/reset";

    //profile
    public static final String GET_PROFILE = "user/profile";
    public static final String UPDATE_PROFILE = "user/profile";
    public static final String USER_POST = "user/posts/{id}";

    //single post
    public static final String SINGLE_POST = "post/{post_id}";


    //get User Profile
    public static final String GET_USER_PROFILE = "user/profile/{id}";


    //Notifications
    public static final String GET_NOTIFICATIONS = "notification";

    //delete Notification
    public static final String DELETE_NOTIFICATIONS = "notification/{id}";

    //delete All Notification
    public static final String DELETE_ALL_NOTIFICATIONS = "notification/all";


    //Create post
    public static final String CREATE_POST = "post";

    //create story
    public static final String CREATE_STORY = "story/upload";


    //get story
    public static final String GET_STORIES = "story";

    //view Story
    public static final String VIEW_STORIES = "story/{story_id}/view";

    //get Stories viewer
    public static final String GET_STORIES_VIEWERS = "story/{story_id}/viewers";

    //get feed
    public static final String GET_FEED = "post/feed";

    // Follow
    public static final String FOLLOW = "follow/follow";

    //unfollow
    public static final String UNFOLLOW = "follow/unfollow";

    //follow Accept
    public static final String FOLLOW_ACCEPT = "follow/accept";

    //suggest
    public static final String SUGGEST = "follow/suggestions";

    //like/unlike post
    public static final String LIKE = "post/{post_id}/like";

    //followers
    public static final String FOLLOWERS = "follow/followers";

    // User followers
    public static final String USER_FOLLOWERS = "follow/followers/{id}";

    //following
    public static final String FOLLOWING = "follow/following";

    // User following
    public static final String USER_FOLLOWING = "follow/following/{id}";

    //search
    public static final String SEARCH = "user/search";


    //comment
    public static final String COMMENT = "post/{post_id}/comment";

    //get comment
    public static final String GET_COMMENT = "post/{post_id}/comments";

    //comment like
    public static final String Like_COMMENT = "post/comment/{comment_id}/like";

    //get reply
    public static final String GET_REPLY = "post/comment/{comment_id}/replies";



    //get replies
    public static final String GET_REPLIES = "comment/{comment_id}/replies";

    //share
    public static final String SHARE = "post/{post_id}/share";

    //save post
    public static final String SAVE = "post/{post_id}/save";

    //get save
    public static final String GET_SAVE = "user/saved-posts";


    //delete account
    public static final String DELETE = "user/account";

    //delete post
    public static final String DELETE_POST = "post/{post_id}";


    //delete story
    public static final String DELETE_STORY = "story/{story_id}";

    //block
    public static final String BLOCK = "user/block";

    //unblock
    public static final String UNBLOCK = "user/unblock";

    //report
    public static final String REPORT = "user/report";

    //get Blocked
    public static final String GET_BLOCKED = "user/blocked";

    //Conversation List
    public static final String CONVERSATION_LIST = "chat/conversations";

    //send messages
    public static final String SEND_MSG = "chat/message";

    //chat History
    public static final String CHAT_HISTORY = "chat/history/{other_id}";

    //chat delete
    public static final String CHAT_DELETE = "chat/message/{message_id}";

    //fav requirements
    public static final String FAV_REQUIREMENTS = "fav/requirements";

    //Status
    public static final String FAV_STATUS = "fav/status";

    //fav Apply
    public static final String FAV_APPLY = "fav/apply";

    //share profile
    public static final String SHARE_PROFILE = "user/share/{id}";


    //GET CREATOR
    public static final String GET_CREATOR = "user/favs";

    // ONLINE STATUS
    public static final String ONLINE = "user/online/{userId}";

    //search fav
    public static final String SEARCH_FAV = "user/search/fav";

    //get balance
    public static final String BALANCE = "wallet/balance";

    //buy coins
    public static final String BUY_COINS = "wallet/buy-coins";

    //buy coins
    public static final String LIST_BUNDLES = "wallet/bundles";

    //buy bundles
    public static final String BUY_BUNDLES = "wallet/purchase-bundle";

    //transactions
    public static final String TRANSACTIONS = "wallet/transactions";

    //call history
    public static final String CALL_HISTORY = "call/history";

    //Support
    public static final String SUPPORT = "support/tickets";


    //online toggle
    public static final String TOGGLE = "user/availability";


    //get membership
    public static final String MEMBERSHIP = "fav/memberships";

    //buy membership
    public static final String BUY_MEMBERSHIP = "fav/buy-membership";


    //my membership
    public static final String MY_MEMBERSHIP = "membership/my";

    //Pause Membership
    public static final String PAUSE_MEMBERSHIP = "membership/pause";

    //Resume membership
    public static final String RESUME_MEMBERSHIP = "membership/resume";



    //membership status
    public static final String STATUS_MEMBERSHIP = "fav/status";

    //get waitlist
    public static final String GET_WAITLIST = "user/waitlist/my-waiters";


    //waitlist
    public static final String WAITLIST = "user/waitlist/join";

    //FEEDBACK
    public static final String FEEDBACK = "call/feedback";

    //call note
    public static final String NOTE = "call/note";

    //waitlist notify
    public static final String WAITLIST_NOTIFY = "user/waitlist/notify";

    //pages
    public static final String PAGES = "pages/{slug}";

    //fetch Unread Counts
    public static final String UNREAD_COUNTS = "user/unread-counts";

    //chat mark
    public static final String MARK_CHAT = "chat/mark-read";

    //call mark
    public static final String MARK_CALL = "call/mark-read";


    //waitlist mark
    public static final String MARK_WAITLIST = "user/waitlist/mark-read";

    //Notification mark
    public static final String MARK_NOTIFICATION = "notification/all-read";

    //fetch token
    public static final String FETCH_TOKEN = "user/fcm-token";

    //create-order
    public static final String CREATE_ORDER = "wallet/create-order";

    //Wallet-Recharge
    public static final String WALLET_RECHARGE = "wallet/recharge";

    //conversation delete
    public static final String DELETE_CONVERSATION = "chat/conversation/delete";


    //pinned
    public static final String PINNED = "chat/settings/pin";

    //Unpinned
    public static final String UNPINNED = "chat/settings/unpin";

    //mute
    public static final String MUTE = "chat/settings/mute";

    //Unmute
    public static final String UNMUTE = "chat/settings/unmute";


    //bank-details
    public static final String BANK_DETAILS = "user/bank-details";


    //Save-bank
    public static final String SAVE_BANK = "user/bank-details";


    //WITHDRAW
    public static final String WITHDRAW = "fav/withdraw";


    private ApiConstants() {}
}
