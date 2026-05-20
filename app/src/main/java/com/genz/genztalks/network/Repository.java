package com.genz.genztalks.network;

import static com.google.android.gms.auth.zzl.getToken;

import androidx.lifecycle.MutableLiveData;

import com.genz.genztalks.helper.FileUtils;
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
import com.genz.genztalks.model.response.GetCommentResponse;
import com.genz.genztalks.model.response.GetFeedResponse;
import com.genz.genztalks.model.response.GetFollowerResponse;
import com.genz.genztalks.model.response.GetFollowingResponse;
import com.genz.genztalks.model.response.GetRepliesResponse;
import com.genz.genztalks.model.response.GetStoriesResponse;
import com.genz.genztalks.model.response.LikeResponse;
import com.genz.genztalks.model.response.NotificationResponse;
import com.genz.genztalks.model.response.ProfileResponse;
import com.genz.genztalks.model.response.RechargeResponse;
import com.genz.genztalks.model.response.ReportResponse;
import com.genz.genztalks.model.response.SaveBankResponse;
import com.genz.genztalks.model.response.SaveResponse;
import com.genz.genztalks.model.response.SearchResponse;
import com.genz.genztalks.model.response.SendMessageResponse;
import com.genz.genztalks.model.response.ShareResponse;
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
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.model.data.UserData;
import com.genz.genztalks.model.response.ForgotOtpResponse;
import com.genz.genztalks.model.response.ForgotResponse;
import com.genz.genztalks.model.response.OtpResponse;
import com.genz.genztalks.model.response.SignupResponse;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.MimeTypeMap;

import androidx.lifecycle.LiveData;

import com.genz.genztalks.model.response.loginResponse;


import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.qualifiers.ApplicationContext;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Repository {

    private final ApiService apiService;
    private final Context context;


    @Inject
    public Repository(@ApplicationContext Context context, ApiService apiService) {
        this.apiService = apiService;
        this.context = context.getApplicationContext();
    }


    // otp for new Signup
    public LiveData<Resource<OtpResponse>> otp(
            String mobile
    ) {
        MutableLiveData<Resource<OtpResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        OtpRequest request = new OtpRequest(mobile);

        apiService.otp(request).enqueue(new Callback<OtpResponse>() {
            @Override
            public void onResponse(Call<OtpResponse> call, Response<OtpResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                Log.e("AuthRepository", "Signup error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });
        return liveData;

    }


    // verify otp for new Signup
    public LiveData<Resource<Verify_otpResponse>> verifyOtp(
            String mobile,
            String otp
    ) {
        MutableLiveData<Resource<Verify_otpResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        Verify_otpRequest request = new Verify_otpRequest(mobile, otp);

        apiService.verify_otp(request).enqueue(new Callback<Verify_otpResponse>() {
            @Override
            public void onResponse(Call<Verify_otpResponse> call, Response<Verify_otpResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<Verify_otpResponse> call, Throwable t) {
                Log.e("AuthRepository", "Signup error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });
        return liveData;

    }


    //Signup
    public LiveData<Resource<SignupResponse>> signup(
            String mobile,
            String fullName,
            String userName,
            String email,
            String gender,
            String password
    ) {
        MutableLiveData<Resource<SignupResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        SignupRequest request = new SignupRequest(mobile, fullName, userName, email, gender, password);

        apiService.signup(request)
                .enqueue(new Callback<SignupResponse>() {
                    @Override
                    public void onResponse(Call<SignupResponse> call, Response<SignupResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            liveData.postValue(Resource.success(response.body()));
                        } else {
                            String errorMsg = "Unknown error";

                            if (response.errorBody() != null) {
                                try {
                                    String errorBodyStr = response.errorBody().string();
                                    JSONObject jsonObject = new JSONObject(errorBodyStr);
                                    errorMsg = jsonObject.optString("message", "Server error");

                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            liveData.postValue(Resource.error(errorMsg,response.code(), null));
                        }
                    }

                    @Override
                    public void onFailure(Call<SignupResponse> call, Throwable t) {
                        Log.e("AuthRepository", "Signup error", t);
                        liveData.postValue(Resource.error(t.getMessage(), 500,null));
                    }
                });

        return liveData;
    }


    //login
    public LiveData<Resource<loginResponse>> login(
            String mobile,
            String password
    ) {
        MutableLiveData<Resource<loginResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        LoginRequest request = new LoginRequest(mobile, password);

        apiService.login(request).enqueue(new Callback<loginResponse>() {
            @Override
            public void onResponse(Call<loginResponse> call, Response<loginResponse> apiResponse) {
                if (apiResponse.isSuccessful() && apiResponse.body() != null) {
                    loginResponse body = apiResponse.body();
                    liveData.postValue(Resource.success(body));

                } else {
                    String errorMsg = "Unknown error";

                    if (apiResponse.errorBody() != null) {
                        try {
                            String errorBodyStr = apiResponse.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, apiResponse.code(), null));
                }
            }

            @Override
            public void onFailure(Call<loginResponse> call, Throwable t) {
                Log.e("AuthRepository", "Login error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });
        return liveData;
    }


    //forgot otp Password
    public LiveData<Resource<ForgotOtpResponse>> forgot_otp(
            String mobile
    ) {
        MutableLiveData<Resource<ForgotOtpResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        Forgot_OtpRequest request = new Forgot_OtpRequest(mobile);

        apiService.forgot_otp(request).enqueue(new Callback<ForgotOtpResponse>() {
            @Override
            public void onResponse(Call<ForgotOtpResponse> call, Response<ForgotOtpResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<ForgotOtpResponse> call, Throwable t) {
                Log.e("AuthRepository", "Signup error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });
        return liveData;

    }


    //Reset Password
    public LiveData<Resource<ForgotResponse>> forgot(
            String mobile,
            String otp,
            String newPassword,
            String confirmPassword
    ) {
        MutableLiveData<Resource<ForgotResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        ForgotRequest request = new ForgotRequest(mobile, otp, newPassword, confirmPassword);

        apiService.forgot_password(request).enqueue(new Callback<ForgotResponse>() {
            @Override
            public void onResponse(Call<ForgotResponse> call, Response<ForgotResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<ForgotResponse> call, Throwable t) {
                Log.e("AuthRepository", "ForgotPassword error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });
        return liveData;
    }


    //Get Profile
    public LiveData<Resource<ProfileResponse>> getProfile(Integer id) {

        MutableLiveData<Resource<ProfileResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_profile(userToken, id).enqueue(new Callback<ProfileResponse>() {

            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                Log.e("ProfileRepo", "Get Profile error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //update Profile
    public LiveData<Resource<updateProfileResponse>> UpdateProfile(
            String fullNameStr,
            String bioStr,
            String ageStr,
            String genderStr,
            boolean isPrivateBool,
            File avatarFile,
            File bannerFile
    ) {

        MutableLiveData<Resource<updateProfileResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        RequestBody fullName = RequestBody.create(fullNameStr, okhttp3.MultipartBody.FORM);
        RequestBody bio = RequestBody.create(bioStr, okhttp3.MultipartBody.FORM);
        RequestBody age = RequestBody.create(ageStr, okhttp3.MultipartBody.FORM);
        RequestBody gender = RequestBody.create(genderStr, okhttp3.MultipartBody.FORM);
        RequestBody isPrivate = RequestBody.create(isPrivateBool ? "1" : "0", okhttp3.MultipartBody.FORM);

        MultipartBody.Part avatarPart = null;
        MultipartBody.Part bannerPart = null;

        if (avatarFile != null) {
            RequestBody avatarRequest = RequestBody.create(avatarFile, okhttp3.MediaType.parse("image/jpeg"));
            avatarPart = MultipartBody.Part.createFormData("avatar", avatarFile.getName(), avatarRequest);
        }

        if (bannerFile != null) {
            RequestBody bannerRequest = RequestBody.create(bannerFile, okhttp3.MediaType.parse("image/jpeg"));
            bannerPart = MultipartBody.Part.createFormData("banner", bannerFile.getName(), bannerRequest);
        }


        apiService.updateProfile(userToken, fullName, bio, age, gender, isPrivate, avatarPart, bannerPart).enqueue(new Callback<updateProfileResponse>() {

            @Override
            public void onResponse(Call<updateProfileResponse> call, Response<updateProfileResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<updateProfileResponse> call, Throwable t) {
                Log.e("ProfileRepo", "Get Profile error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //get user Posts
    public LiveData<Resource<userPostResponse>> userPost(Integer id, int limit, int offset) {

        MutableLiveData<Resource<userPostResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.user_post(userToken, id, limit, offset).enqueue(new Callback<userPostResponse>() {

            @Override
            public void onResponse(Call<userPostResponse> call, Response<userPostResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<userPostResponse> call, Throwable t) {
                Log.e("ProfileRepo", "Get Profile error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //single post
    public LiveData<Resource<postResponse>> Post(Integer id) {

        MutableLiveData<Resource<postResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.post(userToken, id).enqueue(new Callback<postResponse>() {

            @Override
            public void onResponse(Call<postResponse> call, Response<postResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<postResponse> call, Throwable t) {
                Log.e("ProfileRepo", "Get Profile error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //Notifications
    public LiveData<Resource<NotificationResponse>> getNotifications() {

        MutableLiveData<Resource<NotificationResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.get_notifications(userToken).enqueue(new Callback<NotificationResponse>() {

            @Override
            public void onResponse(Call<NotificationResponse> call, Response<NotificationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<NotificationResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Notifications error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //Notification Interaction
    public LiveData<Resource<NotificationResponse>> interaction() {

        MutableLiveData<Resource<NotificationResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.noti_Interaction(userToken, "interaction").enqueue(new Callback<NotificationResponse>() {

            @Override
            public void onResponse(Call<NotificationResponse> call, Response<NotificationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<NotificationResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Notifications error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //Notification Connection
    public LiveData<Resource<NotificationResponse>> connection() {

        MutableLiveData<Resource<NotificationResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.noti_Connections(userToken, "connection").enqueue(new Callback<NotificationResponse>() {

            @Override
            public void onResponse(Call<NotificationResponse> call, Response<NotificationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<NotificationResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Notifications error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    // create Post
    public LiveData<Resource<CreatePostResponse>> createPost(
            String caption,
            ArrayList<String> types,
            ArrayList<File> files
    ) {

        MutableLiveData<Resource<CreatePostResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        // Caption (safe)
        RequestBody captionBody = RequestBody.create(
                caption == null ? "" : caption,
                MediaType.parse("text/plain")
        );


        List<MultipartBody.Part> typeParts = new ArrayList<>();
        for (String t : types) {
            typeParts.add(
                    MultipartBody.Part.createFormData("type[]", t)
            );
        }

        // Media parts
        List<MultipartBody.Part> mediaParts = new ArrayList<>();
        for (File file : files) {
            String mimeType = getMimeType(file); // Detect correct MIME type
            RequestBody fileBody = RequestBody.create(file, MediaType.parse(mimeType));

            MultipartBody.Part part = MultipartBody.Part.createFormData(
                    "media",
                    file.getName(),
                    fileBody
            );
            mediaParts.add(part);
        }

        String token = SharedPref.getInstance(context).getToken();
        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.createPost(token, mediaParts, captionBody, typeParts)
                .enqueue(new Callback<CreatePostResponse>() {

                    @Override
                    public void onResponse(Call<CreatePostResponse> call,
                                           Response<CreatePostResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {
                            liveData.postValue(Resource.success(response.body()));
                        } else {
                            liveData.postValue(Resource.error(
                                    "Server error: " + response.code(), response.code(),null
                            ));
                        }
                    }

                    @Override
                    public void onFailure(Call<CreatePostResponse> call, Throwable t) {
                        liveData.postValue(Resource.error(t.getMessage(), 500,null));
                    }
                });

        return liveData;
    }

    private String getMimeType(File file) {
        String extension = MimeTypeMap.getFileExtensionFromUrl(file.getName());
        if (extension != null) {
            String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.toLowerCase());
            if (type != null) return type;
        }
        return "application/octet-stream"; // fallback
    }


    // create Story
    public LiveData<Resource<CreateStoryResponse>> createStory(
            String type,
            File media
    ) {

        MutableLiveData<Resource<CreateStoryResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));


        RequestBody typeBody = RequestBody.create(type, MediaType.parse("text/plain"));


        MultipartBody.Part mediaPart = null;
        if (media != null) {
            String mimeType;
            String fileName = media.getName().toLowerCase();

            if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                mimeType = "image/jpeg";
            } else if (fileName.endsWith(".png")) {
                mimeType = "image/png";
            } else if (fileName.endsWith(".mp4")) {
                mimeType = "video/mp4";
            } else if (fileName.endsWith(".mov")) {
                mimeType = "video/quicktime";
            } else {
                mimeType = "application/octet-stream";
            }

            RequestBody mediaRequest = RequestBody.create(media, MediaType.parse(mimeType));
            mediaPart = MultipartBody.Part.createFormData("media", media.getName(), mediaRequest);
        }

        // Get user token
        String userToken = SharedPref.getInstance(context).getToken();
        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        // Call API
        apiService.createStory(userToken, typeBody, mediaPart)
                .enqueue(new Callback<CreateStoryResponse>() {
                    @Override
                    public void onResponse(Call<CreateStoryResponse> call, Response<CreateStoryResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            liveData.postValue(Resource.success(response.body()));
                        } else {
                            String errorMsg = "Unknown error";
                            if (response.errorBody() != null) {
                                try {
                                    String errorBodyStr = response.errorBody().string();
                                    JSONObject jsonObject = new JSONObject(errorBodyStr);
                                    errorMsg = jsonObject.optString("message", "Server error");
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            liveData.postValue(Resource.error(errorMsg, response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<CreateStoryResponse> call, Throwable t) {
                        Log.e("CreatePostRepo", "Create post error", t);
                        liveData.postValue(Resource.error(t.getMessage(), 500,null));
                    }
                });

        return liveData;
    }


    //Get Stories
    public LiveData<Resource<GetStoriesResponse>> getStories() {

        MutableLiveData<Resource<GetStoriesResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.get_Stories(userToken).enqueue(new Callback<GetStoriesResponse>() {

            @Override
            public void onResponse(Call<GetStoriesResponse> call, Response<GetStoriesResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<GetStoriesResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Stories error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //get Feed
    public LiveData<Resource<GetFeedResponse>> getFeed(int limit, int offset) {

        MutableLiveData<Resource<GetFeedResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_Feed(userToken, limit, offset).enqueue(new Callback<GetFeedResponse>() {

            @Override
            public void onResponse(Call<GetFeedResponse> call, Response<GetFeedResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<GetFeedResponse> call, Throwable t) {
                Log.e("FeedRepo", "Get Feed error", t);
                liveData.postValue(Resource.error(t.getMessage(),500,null));
            }
        });

        return liveData;
    }


    //get user profile
    public LiveData<Resource<ProfileResponse>> getUserProfile(Integer id) {

        MutableLiveData<Resource<ProfileResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_User_Profile(userToken, id).enqueue(new Callback<ProfileResponse>() {

            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                Log.e("ProfileRepo", "Get Profile error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    // Follow
    public LiveData<Resource<FollowResponse>> follow(Integer followId) {

        MutableLiveData<Resource<FollowResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        FollowRequest request = new FollowRequest(followId);

        apiService.follow(userToken, request).enqueue(new Callback<FollowResponse>() {

            @Override
            public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<FollowResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Stories error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }

    //unfollow
    public LiveData<Resource<FollowResponse>> unfollow(Integer followId) {

        MutableLiveData<Resource<FollowResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        FollowRequest request = new FollowRequest(followId);

        apiService.unfollow(userToken, request).enqueue(new Callback<FollowResponse>() {

            @Override
            public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<FollowResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Stories error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //follow Accept
    public LiveData<Resource<FollowResponse>> follow_Accept(Integer followId) {

        MutableLiveData<Resource<FollowResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        AcceptRequest request = new AcceptRequest(followId);

        apiService.followAccept(userToken, request).enqueue(new Callback<FollowResponse>() {

            @Override
            public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<FollowResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Stories error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //get suggestion
    public LiveData<Resource<SuggestResponse>> getSuggest() {

        MutableLiveData<Resource<SuggestResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_Suggest(userToken).enqueue(new Callback<SuggestResponse>() {

            @Override
            public void onResponse(Call<SuggestResponse> call, Response<SuggestResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<SuggestResponse> call, Throwable t) {
                Log.e("ProfileRepo", "Get Profile error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //like/unlike
    public LiveData<Resource<LikeResponse>> like(Integer postId) {

        MutableLiveData<Resource<LikeResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.Like(userToken, postId).enqueue(new Callback<LikeResponse>() {

            @Override
            public void onResponse(Call<LikeResponse> call, Response<LikeResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<LikeResponse> call, Throwable t) {
                Log.e("LikeRepo", "Likes error", t);
                liveData.postValue(Resource.error(t.getMessage(),500,null));
            }
        });

        return liveData;
    }

    //view Story
    public LiveData<Resource<ViewStoryResponse>> viewStory(Integer storyId) {

        MutableLiveData<Resource<ViewStoryResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.View_Story(userToken, storyId).enqueue(new Callback<ViewStoryResponse>() {

            @Override
            public void onResponse(Call<ViewStoryResponse> call, Response<ViewStoryResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<ViewStoryResponse> call, Throwable t) {
                Log.e("StoryRepo", "view Story error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //Story viewer
    public LiveData<Resource<StoryViewerResponse>> storyViewer(Integer storyId) {

        MutableLiveData<Resource<StoryViewerResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.storyViewers(userToken, storyId).enqueue(new Callback<StoryViewerResponse>() {

            @Override
            public void onResponse(Call<StoryViewerResponse> call, Response<StoryViewerResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<StoryViewerResponse> call, Throwable t) {
                Log.e("StoryRepo", "view Story error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //get Followers
    public LiveData<Resource<GetFollowerResponse>> getFollowers() {

        MutableLiveData<Resource<GetFollowerResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.get_Followers(userToken).enqueue(new Callback<GetFollowerResponse>() {

            @Override
            public void onResponse(Call<GetFollowerResponse> call, Response<GetFollowerResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<GetFollowerResponse> call, Throwable t) {
                Log.e("followerRepo", "view Follower error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //get user Followers
    public LiveData<Resource<GetFollowerResponse>> getUserFollowers(Integer userId) {

        MutableLiveData<Resource<GetFollowerResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.user_Followers(userToken, userId).enqueue(new Callback<GetFollowerResponse>() {

            @Override
            public void onResponse(Call<GetFollowerResponse> call, Response<GetFollowerResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<GetFollowerResponse> call, Throwable t) {
                Log.e("followerRepo", "view Follower error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //get Following
    public LiveData<Resource<GetFollowingResponse>> getFollowing() {

        MutableLiveData<Resource<GetFollowingResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.get_Following(userToken).enqueue(new Callback<GetFollowingResponse>() {

            @Override
            public void onResponse(Call<GetFollowingResponse> call, Response<GetFollowingResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<GetFollowingResponse> call, Throwable t) {
                Log.e("followerRepo", "view Follower error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //user Following
    public LiveData<Resource<GetFollowingResponse>> userFollowing(Integer userId) {

        MutableLiveData<Resource<GetFollowingResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.user_Following(userToken, userId).enqueue(new Callback<GetFollowingResponse>() {

            @Override
            public void onResponse(Call<GetFollowingResponse> call, Response<GetFollowingResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<GetFollowingResponse> call, Throwable t) {
                Log.e("followerRepo", "view Follower error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }

    //search
    public LiveData<Resource<SearchResponse>> getSearch(String q, int limit) {

        MutableLiveData<Resource<SearchResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_Search(userToken, q, limit).enqueue(new Callback<SearchResponse>() {

            @Override
            public void onResponse(Call<SearchResponse> call, Response<SearchResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<SearchResponse> call, Throwable t) {
                Log.e("FeedRepo", "Get Feed error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //comment
    public LiveData<Resource<CommentResponse>> Comment(Integer postId, String content) {

        MutableLiveData<Resource<CommentResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        commentRequest request = new commentRequest(content);

        apiService.comment(userToken, postId, request).enqueue(new Callback<CommentResponse>() {

            @Override
            public void onResponse(Call<CommentResponse> call, Response<CommentResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<CommentResponse> call, Throwable t) {
                Log.e("NotificationRepo", "Get Stories error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }



    //reply
    public LiveData<Resource<replyResponse>> reply(Integer postId, String content, Integer parentId) {

        MutableLiveData<Resource<replyResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        commentRequest request = new commentRequest(content, parentId);

        apiService.reply(token, postId, request).enqueue(new Callback<replyResponse>() {
            @Override
            public void onResponse(Call<replyResponse> call, Response<replyResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Error sending reply", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<replyResponse> call, Throwable t) {
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //get Comments
    public LiveData<Resource<GetCommentResponse>> getComments(int postId, int limit, int offset) {

        MutableLiveData<Resource<GetCommentResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_Comment(userToken, postId, limit, offset).enqueue(new Callback<GetCommentResponse>() {

            @Override
            public void onResponse(Call<GetCommentResponse> call, Response<GetCommentResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<GetCommentResponse> call, Throwable t) {
                Log.e("FeedRepo", "Get Feed error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //comment-like
    public LiveData<Resource<commentLikeResponse>> commentLike(Integer commentId) {

        MutableLiveData<Resource<commentLikeResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.commentLike(userToken, commentId).enqueue(new Callback<commentLikeResponse>() {

            @Override
            public void onResponse(Call<commentLikeResponse> call, Response<commentLikeResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<commentLikeResponse> call, Throwable t) {
                Log.e("LikeRepo", "Likes error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    // get Replies
    public LiveData<Resource<getReplyResponse>> getReplies(Integer commentId) {

        MutableLiveData<Resource<getReplyResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.getReply(userToken, commentId).enqueue(new Callback<getReplyResponse>() {

            @Override
            public void onResponse(Call<getReplyResponse> call, Response<getReplyResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<getReplyResponse> call, Throwable t) {
                Log.e("CommentRepo", "Get Replies error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //save
    public LiveData<Resource<SaveResponse>> Save(Integer postId) {

        MutableLiveData<Resource<SaveResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.Save(userToken, postId).enqueue(new Callback<SaveResponse>() {

            @Override
            public void onResponse(Call<SaveResponse> call, Response<SaveResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<SaveResponse> call, Throwable t) {
                Log.e("LikeRepo", "Likes error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }

    //share
    public LiveData<Resource<ShareResponse>> Share(Integer postId, Integer receiverId) {

        MutableLiveData<Resource<ShareResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        ShareRequest request = new ShareRequest(receiverId);

        apiService.Share(userToken, postId, request).enqueue(new Callback<ShareResponse>() {

            @Override
            public void onResponse(Call<ShareResponse> call, Response<ShareResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<ShareResponse> call, Throwable t) {
                Log.e("LikeRepo", "Likes error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //Delete
    public LiveData<Resource<DeleteResponse>> Delete() {

        MutableLiveData<Resource<DeleteResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.Delete(userToken).enqueue(new Callback<DeleteResponse>() {

            @Override
            public void onResponse(Call<DeleteResponse> call, Response<DeleteResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<DeleteResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //Delete post
    public LiveData<Resource<DeletePostResponse>> deletePost(Integer postId) {

        MutableLiveData<Resource<DeletePostResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.delete_Post(userToken, postId).enqueue(new Callback<DeletePostResponse>() {

            @Override
            public void onResponse(Call<DeletePostResponse> call, Response<DeletePostResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<DeletePostResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //Delete story
    public LiveData<Resource<DeleteStoryResponse>> deleteStory(Integer storyId) {

        MutableLiveData<Resource<DeleteStoryResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.delete_Story(userToken, storyId).enqueue(new Callback<DeleteStoryResponse>() {

            @Override
            public void onResponse(Call<DeleteStoryResponse> call, Response<DeleteStoryResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<DeleteStoryResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }

    //get save
    public LiveData<Resource<userPostResponse>> getSave(int limit, int offset) {

        MutableLiveData<Resource<userPostResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.get_Save(userToken, limit, offset).enqueue(new Callback<userPostResponse>() {

            @Override
            public void onResponse(Call<userPostResponse> call, Response<userPostResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<userPostResponse> call, Throwable t) {
                Log.e("SaveRepo", "Get Save error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //delete Notifications
    public LiveData<Resource<DeleteNotificationResponse>> deleteNotification(Integer id) {

        MutableLiveData<Resource<DeleteNotificationResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.delete_Notification(userToken, id).enqueue(new Callback<DeleteNotificationResponse>() {

            @Override
            public void onResponse(Call<DeleteNotificationResponse> call, Response<DeleteNotificationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<DeleteNotificationResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //delete Notifications
    public LiveData<Resource<DeleteNotificationResponse>> deleteAllNotification() {

        MutableLiveData<Resource<DeleteNotificationResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.delete_all_Notification(userToken).enqueue(new Callback<DeleteNotificationResponse>() {

            @Override
            public void onResponse(Call<DeleteNotificationResponse> call, Response<DeleteNotificationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<DeleteNotificationResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //Block
    public LiveData<Resource<BlockResponse>> Block(Integer id) {

        MutableLiveData<Resource<BlockResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        blockRequest request = new blockRequest(id);

        apiService.Block(userToken, request).enqueue(new Callback<BlockResponse>() {

            @Override
            public void onResponse(Call<BlockResponse> call, Response<BlockResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<BlockResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //Unblock
    public LiveData<Resource<UnblockResponse>> Unblock(Integer id) {

        MutableLiveData<Resource<UnblockResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        UnblockRequest request = new UnblockRequest(id);

        apiService.Unblock(userToken, request).enqueue(new Callback<UnblockResponse>() {

            @Override
            public void onResponse(Call<UnblockResponse> call, Response<UnblockResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<UnblockResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //Report
    public LiveData<Resource<ReportResponse>> Report(int reportId, String reason) {

        MutableLiveData<Resource<ReportResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        reportRequest request = new reportRequest(reportId, reason);

        apiService.Report(userToken, request).enqueue(new Callback<ReportResponse>() {

            @Override
            public void onResponse(Call<ReportResponse> call, Response<ReportResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<ReportResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //get blocked user
    public LiveData<Resource<getBlockedResponse>> getBlocked() {

        MutableLiveData<Resource<getBlockedResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.getBlocked(userToken).enqueue(new Callback<getBlockedResponse>() {

            @Override
            public void onResponse(Call<getBlockedResponse> call, Response<getBlockedResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<getBlockedResponse> call, Throwable t) {
                Log.e("SaveRepo", "Get Save error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //get Conversation List
    public LiveData<Resource<ConversationResponse>> Conversation() {

        MutableLiveData<Resource<ConversationResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.ConversationList(userToken).enqueue(new Callback<ConversationResponse>() {

            @Override
            public void onResponse(Call<ConversationResponse> call, Response<ConversationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<ConversationResponse> call, Throwable t) {
                Log.e("SaveRepo", "Get Save error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //send msg
    public LiveData<Resource<SendMessageResponse>> sendMessage(
            int receiverId,
            String content,
            String type,
            Uri mediaUri
    ) {

        MutableLiveData<Resource<SendMessageResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();
        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        RequestBody receiverIdBody =
                RequestBody.create(MediaType.parse("text/plain"), String.valueOf(receiverId));

        RequestBody contentBody =
                RequestBody.create(MediaType.parse("text/plain"),
                        content != null ? content : "");

        RequestBody typeBody =
                RequestBody.create(MediaType.parse("text/plain"),
                        type != null ? type : "");

        MultipartBody.Part filePart = null;

        if (mediaUri != null) {
            try {

                File file = FileUtils.getFileFromUri(context, mediaUri);

//                String mimeType = context.getContentResolver().getType(mediaUri);

                String mimeType = context.getContentResolver().getType(mediaUri);

                if (type.equals("audio")) {
                    mimeType = "audio/m4a";
                }

                if (mimeType == null) {

                    String name = file.getName().toLowerCase();

                    if (name.endsWith(".mp4")) {
                        mimeType = "video/mp4";
                    } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
                        mimeType = "image/jpeg";
                    } else if (name.endsWith(".png")) {
                        mimeType = "image/png";
                    } else if (name.endsWith(".mp3")) {
                        mimeType = "audio/mpeg";
                    } else if (name.endsWith(".m4a")) {
                        mimeType = "audio/mp4";
                    } else if (name.endsWith(".aac")) {
                        mimeType = "audio/aac";
                    } else if (name.endsWith(".wav")) {
                        mimeType = "audio/wav";
                    } else {
                        mimeType = "application/octet-stream";
                    }
                }

                Log.d("UPLOAD_DEBUG", "MimeType: " + mimeType);

                RequestBody requestFile =
                        RequestBody.create(MediaType.parse(mimeType), file);


                String fileName = file.getName();

                if (!fileName.contains(".")) {
                    fileName = fileName + ".m4a";
                }

                filePart = MultipartBody.Part.createFormData(
                        "file",
                        fileName,
                        requestFile
                );

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        apiService.sendMessage(userToken, receiverIdBody, contentBody, typeBody, filePart)
                .enqueue(new Callback<SendMessageResponse>() {

                    @Override
                    public void onResponse(Call<SendMessageResponse> call,
                                           Response<SendMessageResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {
                            liveData.postValue(Resource.success(response.body()));
                        } else {
                            liveData.postValue(Resource.error("Upload failed", response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<SendMessageResponse> call, Throwable t) {
                        liveData.postValue(Resource.error(t.getMessage(), 500,null));
                    }
                });

        return liveData;
    }


    //chat History
    public LiveData<Resource<ChatHistoryResponse>> chatHistory(Integer id) {

        MutableLiveData<Resource<ChatHistoryResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.chatHistory(userToken, id).enqueue(new Callback<ChatHistoryResponse>() {

            @Override
            public void onResponse(Call<ChatHistoryResponse> call, Response<ChatHistoryResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<ChatHistoryResponse> call, Throwable t) {
                Log.e("SaveRepo", "Get Save error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }

    //Chat Delete
    public LiveData<Resource<DeleteChatResponse>> deleteChat(Integer id) {

        MutableLiveData<Resource<DeleteChatResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.deleteChat(userToken, id).enqueue(new Callback<DeleteChatResponse>() {

            @Override
            public void onResponse(Call<DeleteChatResponse> call, Response<DeleteChatResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<DeleteChatResponse> call, Throwable t) {
                Log.e("DeleteRepo", "Delete error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //get fav Requirements
    public LiveData<Resource<favResponse>> favRequirements() {

        MutableLiveData<Resource<favResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.favRequirement(userToken).enqueue(new Callback<favResponse>() {

            @Override
            public void onResponse(Call<favResponse> call, Response<favResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg, response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<favResponse> call, Throwable t) {
                Log.e("favRepo", "Get Save error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //fav apply
    public LiveData<Resource<FavApplyResponse>> favApply(
            String fullNameStr,
            String bioStr,
            List<String> answersList,
            File adharFrontFile,
            File adharBackFile,
            File selfieVideoFile
    ) {

        MutableLiveData<Resource<FavApplyResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        try {

            // 🔹 Convert normal fields
            RequestBody fullName = RequestBody.create(
                    fullNameStr,
                    MultipartBody.FORM
            );

            RequestBody bio = RequestBody.create(
                    bioStr,
                    MultipartBody.FORM
            );

            JSONArray jsonArray = new JSONArray(answersList);
            RequestBody answers = RequestBody.create(
                    jsonArray.toString(),
                    MultipartBody.FORM
            );

            // 🔹 Aadhaar Front
            RequestBody frontRequest = RequestBody.create(
                    adharFrontFile,
                    MediaType.parse("image/jpeg")
            );

            MultipartBody.Part frontPart =
                    MultipartBody.Part.createFormData(
                            "adhar_front",
                            adharFrontFile.getName(),
                            frontRequest
                    );

            // 🔹 Aadhaar Back
            RequestBody backRequest = RequestBody.create(
                    adharBackFile,
                    MediaType.parse("image/jpeg")
            );

            MultipartBody.Part backPart =
                    MultipartBody.Part.createFormData(
                            "adhar_back",
                            adharBackFile.getName(),
                            backRequest
                    );

            RequestBody videoRequest = RequestBody.create(
                    selfieVideoFile,
                    MediaType.parse("video/mp4")
            );

            MultipartBody.Part videoPart =
                    MultipartBody.Part.createFormData(
                            "selfie_video",
                            selfieVideoFile.getName(),
                            videoRequest
                    );

            apiService.favApply(
                    userToken,
                    fullName,
                    bio,
                    answers,
                    frontPart,
                    backPart,
                    videoPart
            ).enqueue(new Callback<FavApplyResponse>() {

                @Override
                public void onResponse(Call<FavApplyResponse> call,
                                       Response<FavApplyResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {
                        liveData.postValue(Resource.success(response.body()));
                    } else {

                        String errorMsg = "Unknown error";

                        try {
                            if (response.errorBody() != null) {
                                String errorBody = response.errorBody().string();
                                JSONObject obj = new JSONObject(errorBody);
                                errorMsg = obj.optString("message", "Server error");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        liveData.postValue(Resource.error(errorMsg,response.code(), null));
                    }
                }

                @Override
                public void onFailure(Call<FavApplyResponse> call, Throwable t) {
                    liveData.postValue(Resource.error(t.getMessage(),500 ,null));
                }
            });

        } catch (Exception e) {
            liveData.postValue(Resource.error(e.getMessage(),500, null));
        }

        return liveData;
    }

    //share profile
    public LiveData<Resource<shareProfileResponse>> shareProfile(int userId) {

        MutableLiveData<Resource<shareProfileResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.shareProfile(userToken, userId)
                .enqueue(new Callback<shareProfileResponse>() {

                    @Override
                    public void onResponse(
                            Call<shareProfileResponse> call,
                            Response<shareProfileResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            String errorMsg = "Something went wrong";

                            try {
                                if (response.errorBody() != null) {
                                    String errorStr =
                                            response.errorBody().string();

                                    JSONObject obj =
                                            new JSONObject(errorStr);

                                    errorMsg = obj.optString(
                                            "message",
                                            "Server error"
                                    );
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(
                                    Resource.error(errorMsg, response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<shareProfileResponse> call,
                            Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }

    //get creator
    public LiveData<Resource<favCreatorResponse>> getCreator(int limit, int offset) {

        MutableLiveData<Resource<favCreatorResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.favCreator(userToken, limit, offset).enqueue(new Callback<favCreatorResponse>() {

            @Override
            public void onResponse(Call<favCreatorResponse> call, Response<favCreatorResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<favCreatorResponse> call, Throwable t) {
                Log.e("fav error", "Get creator error", t);
                liveData.postValue(Resource.error(t.getMessage(),500, null));
            }
        });

        return liveData;
    }


    //fav Status
    public LiveData<Resource<favStatusResponse>> favStatus() {

        MutableLiveData<Resource<favStatusResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.favStatus(userToken)
                .enqueue(new Callback<favStatusResponse>() {

                    @Override
                    public void onResponse(
                            Call<favStatusResponse> call,
                            Response<favStatusResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            String errorMsg = "Something went wrong";

                            try {
                                if (response.errorBody() != null) {
                                    String errorStr =
                                            response.errorBody().string();

                                    JSONObject obj =
                                            new JSONObject(errorStr);

                                    errorMsg = obj.optString(
                                            "message",
                                            "Server error"
                                    );
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(
                                    Resource.error(errorMsg, response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<favStatusResponse> call,
                            Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    //online
    public LiveData<Resource<onlineResponse>> online(int userId) {

        MutableLiveData<Resource<onlineResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.online(userToken, userId)
                .enqueue(new Callback<onlineResponse>() {

                    @Override
                    public void onResponse(
                            Call<onlineResponse> call,
                            Response<onlineResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            String errorMsg = "Something went wrong";

                            try {
                                if (response.errorBody() != null) {
                                    String errorStr =
                                            response.errorBody().string();

                                    JSONObject obj =
                                            new JSONObject(errorStr);

                                    errorMsg = obj.optString(
                                            "message",
                                            "Server error"
                                    );
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(
                                    Resource.error(errorMsg,response.code(), null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<onlineResponse> call,
                            Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }

    //fav Search
    public LiveData<Resource<favSearchResponse>> favSearch(String q, int limit) {

        MutableLiveData<Resource<favSearchResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }


        apiService.favSearch(userToken, q, limit).enqueue(new Callback<favSearchResponse>() {

            @Override
            public void onResponse(Call<favSearchResponse> call, Response<favSearchResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {

                    String errorMsg = "Unknown error";

                    if (response.errorBody() != null) {
                        try {
                            String errorBodyStr = response.errorBody().string();
                            JSONObject jsonObject = new JSONObject(errorBodyStr);
                            errorMsg = jsonObject.optString("message", "Server error");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    liveData.postValue(Resource.error(errorMsg,response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<favSearchResponse> call, Throwable t) {
                Log.e("FeedRepo", "Get Feed error", t);
                liveData.postValue(Resource.error(t.getMessage(), 500,null));
            }
        });

        return liveData;
    }


    //balance
    public LiveData<Resource<balanceResponse>> balance() {

        MutableLiveData<Resource<balanceResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.balance(userToken)
                .enqueue(new Callback<balanceResponse>() {

                    @Override
                    public void onResponse(
                            Call<balanceResponse> call,
                            Response<balanceResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            String errorMsg = "Something went wrong";

                            try {
                                if (response.errorBody() != null) {
                                    String errorStr =
                                            response.errorBody().string();

                                    JSONObject obj =
                                            new JSONObject(errorStr);

                                    errorMsg = obj.optString(
                                            "message",
                                            "Server error"
                                    );
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(
                                    Resource.error(errorMsg, response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<balanceResponse> call,
                            Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    //bundles
    public LiveData<Resource<bundlesResponse>> bundles() {

        MutableLiveData<Resource<bundlesResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.bundles(userToken)
                .enqueue(new Callback<bundlesResponse>() {

                    @Override
                    public void onResponse(
                            Call<bundlesResponse> call,
                            Response<bundlesResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            String errorMsg = "Something went wrong";

                            try {
                                if (response.errorBody() != null) {
                                    String errorStr =
                                            response.errorBody().string();

                                    JSONObject obj =
                                            new JSONObject(errorStr);

                                    errorMsg = obj.optString(
                                            "message",
                                            "Server error"
                                    );
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(
                                    Resource.error(errorMsg, response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<bundlesResponse> call,
                            Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    //transactions
    public LiveData<Resource<transactionResponse>> transactions() {

        MutableLiveData<Resource<transactionResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.transaction(userToken)
                .enqueue(new Callback<transactionResponse>() {

                    @Override
                    public void onResponse(
                            Call<transactionResponse> call,
                            Response<transactionResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            String errorMsg = "Something went wrong";

                            try {
                                if (response.errorBody() != null) {
                                    String errorStr =
                                            response.errorBody().string();

                                    JSONObject obj =
                                            new JSONObject(errorStr);

                                    errorMsg = obj.optString(
                                            "message",
                                            "Server error"
                                    );
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(
                                    Resource.error(errorMsg, response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<transactionResponse> call,
                            Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    // call history
    public LiveData<Resource<callHistoryResponse>> callHistory() {

        MutableLiveData<Resource<callHistoryResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.call_history(userToken)
                .enqueue(new Callback<callHistoryResponse>() {

                    @Override
                    public void onResponse(Call<callHistoryResponse> call,
                                           Response<callHistoryResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            liveData.postValue(
                                    Resource.error("Something went wrong", response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<callHistoryResponse> call,
                                          Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }

    //support ticket
    public LiveData<Resource<supportResponse>> supportTicket(
            String subject,
            String description,
            String category,
            Integer callId
    ) {

        MutableLiveData<Resource<supportResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        supportRequest request =
                new supportRequest(subject, description, category, callId);

        apiService.supportTicket(token, request)
                .enqueue(new Callback<supportResponse>() {

                    @Override
                    public void onResponse(Call<supportResponse> call,
                                           Response<supportResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            String errorMsg = "Server error";

                            try {
                                if (response.errorBody() != null) {

                                    String error = response.errorBody().string();
                                    JSONObject obj = new JSONObject(error);

                                    errorMsg = obj.optString("message", "Server error");
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(Resource.error(errorMsg, response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<supportResponse> call, Throwable t) {
                        liveData.postValue(Resource.error(t.getMessage(), 500,null));
                    }
                });

        return liveData;
    }


    //get support
    public LiveData<Resource<getSupportResponse>> getSupport() {

        MutableLiveData<Resource<getSupportResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.getSupport(userToken)
                .enqueue(new Callback<getSupportResponse>() {

                    @Override
                    public void onResponse(Call<getSupportResponse> call,
                                           Response<getSupportResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            liveData.postValue(
                                    Resource.error("Something went wrong", response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<getSupportResponse> call,
                                          Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network Error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    // toggle
    public LiveData<Resource<toggleResponse>> toggleAvailability(String status) {

        MutableLiveData<Resource<toggleResponse>> liveData = new MutableLiveData<>();
        liveData.postValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        toggleRequest request = new toggleRequest(status);

        apiService.toggle(token, request)
                .enqueue(new Callback<toggleResponse>() {

                    @Override
                    public void onResponse(Call<toggleResponse> call,
                                           Response<toggleResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            String errorMsg = "Server error";

                            try {
                                if (response.errorBody() != null) {

                                    String error = response.errorBody().string();
                                    JSONObject obj = new JSONObject(error);

                                    errorMsg = obj.optString("message", "Server error");
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            liveData.postValue(Resource.error(errorMsg, response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<toggleResponse> call, Throwable t) {

                        liveData.postValue(Resource.error(t.getMessage(),500, null));
                    }
                });

        return liveData;
    }


    //get membership
    public LiveData<Resource<membershipResponse>> getMemberShip() {

        MutableLiveData<Resource<membershipResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.getMembership(userToken)
                .enqueue(new Callback<membershipResponse>() {

                    @Override
                    public void onResponse(Call<membershipResponse> call,
                                           Response<membershipResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            liveData.postValue(
                                    Resource.error("Something went wrong",response.code(), null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<membershipResponse> call,
                                          Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network Error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }



    // My membership
    public LiveData<Resource<myMembershipResponse>> myMembership() {

        MutableLiveData<Resource<myMembershipResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));


        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        apiService.myMembership(token).enqueue(new Callback<myMembershipResponse>() {
            @Override
            public void onResponse(Call<myMembershipResponse> call, Response<myMembershipResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to load my Membership", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<myMembershipResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }



    // pause membership
    public LiveData<Resource<pauseMembershipResponse>> pauseMembership() {

        MutableLiveData<Resource<pauseMembershipResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));


        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        apiService.pauseMembership(token).enqueue(new Callback<pauseMembershipResponse>() {
            @Override
            public void onResponse(Call<pauseMembershipResponse> call, Response<pauseMembershipResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to Pause Membership", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<pauseMembershipResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }



    // resume membership
    public LiveData<Resource<resumeMembershipResponse>> resumeMembership() {

        MutableLiveData<Resource<resumeMembershipResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));


        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        apiService.resumeMembership(token).enqueue(new Callback<resumeMembershipResponse>() {
            @Override
            public void onResponse(Call<resumeMembershipResponse> call, Response<resumeMembershipResponse> response) {

                if (response.isSuccessful()) {

                    if (response.body() != null) {
                        liveData.postValue(Resource.success(response.body()));
                    } else {
                        resumeMembershipResponse dummy = new resumeMembershipResponse();
                        dummy.setMessage("Membership resumed");

                        liveData.postValue(Resource.success(dummy));
                    }

                } else {
                    liveData.postValue(Resource.error("Failed to Resume Membership", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<resumeMembershipResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }


    //membership Status
    public LiveData<Resource<membershipStatusResponse>> membershipStatus() {

        MutableLiveData<Resource<membershipStatusResponse>> liveData = new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.membershipStatus(token)
                .enqueue(new Callback<membershipStatusResponse>() {
                    @Override
                    public void onResponse(Call<membershipStatusResponse> call,
                                           Response<membershipStatusResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            liveData.postValue(Resource.error("Error", response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<membershipStatusResponse> call, Throwable t) {

                        liveData.postValue(Resource.error(t.getMessage(),500, null));
                    }
                });

        return liveData;
    }


    //buy membership
    public LiveData<Resource<buyMembershipResponse>> buyMembership(int bundleId) {

        MutableLiveData<Resource<buyMembershipResponse>> liveData = new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        memberRequest request = new memberRequest(bundleId);

        apiService.buyMembership(token, request)
                .enqueue(new Callback<buyMembershipResponse>() {
                    @Override
                    public void onResponse(Call<buyMembershipResponse> call,
                                           Response<buyMembershipResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            String errorMsg = "Purchase Failed";

                            if (response.code() == 403) {
                                try {
                                    if (response.errorBody() != null) {

                                        String errorBody = response.errorBody().string();

                                        JSONObject jsonObject = new JSONObject(errorBody);
                                        errorMsg = jsonObject.optString("message", errorMsg);
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }

                            liveData.postValue(Resource.error(errorMsg, response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<buyMembershipResponse> call, Throwable t) {

                        liveData.postValue(Resource.error(t.getMessage(),500, null));
                    }
                });

        return liveData;
    }


    //get waitlist
    public LiveData<Resource<getWaitlistResponse>> getWaitlist() {

        MutableLiveData<Resource<getWaitlistResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.getWaitlist(userToken)
                .enqueue(new Callback<getWaitlistResponse>() {

                    @Override
                    public void onResponse(Call<getWaitlistResponse> call,
                                           Response<getWaitlistResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            liveData.postValue(
                                    Resource.error("Something went wrong", response.code(),null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<getWaitlistResponse> call,
                                          Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network Error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    //feedback
    public LiveData<Resource<feedbackResponse>> sendFeedback(int favId, String message, int rating) {

        MutableLiveData<Resource<feedbackResponse>> liveData = new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        feedbackRequest request = new feedbackRequest(favId, message, rating);

        apiService.feedback(token, request)
                .enqueue(new Callback<feedbackResponse>() {

                    @Override
                    public void onResponse(Call<feedbackResponse> call, Response<feedbackResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            liveData.postValue(Resource.error("Feedback Failed", response.code(),null));
                        }

                    }

                    @Override
                    public void onFailure(Call<feedbackResponse> call, Throwable t) {

                        liveData.postValue(Resource.error(t.getMessage(),500, null));

                    }
                });

        return liveData;
    }

    //note
    public LiveData<Resource<noteResponse>> addCallNote(int otherUserId, int callId, String note) {

        MutableLiveData<Resource<noteResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        noteRequest request = new noteRequest(otherUserId, note, callId);

        apiService.note(token, request)
                .enqueue(new Callback<noteResponse>() {

                    @Override
                    public void onResponse(Call<noteResponse> call, Response<noteResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {
                            liveData.postValue(Resource.success(response.body()));
                        } else {
                            liveData.postValue(Resource.error("Failed to save note", response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<noteResponse> call, Throwable t) {
                        liveData.postValue(Resource.error(t.getMessage(),500, null));
                    }
                });

        return liveData;
    }


    //waitlist
    public LiveData<Resource<waitlistResponse>> addToWaitlist(int creatorId) {

        MutableLiveData<Resource<waitlistResponse>> liveData = new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        waitlistRequest request = new waitlistRequest(creatorId);

        apiService.waitList(token, request)
                .enqueue(new Callback<waitlistResponse>() {

                    @Override
                    public void onResponse(Call<waitlistResponse> call,
                                           Response<waitlistResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            liveData.postValue(Resource.error("Failed to join waitlist", response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<waitlistResponse> call, Throwable t) {

                        liveData.postValue(Resource.error(t.getMessage(), 500,null));

                    }
                });

        return liveData;
    }


    //waitlist notify
    public LiveData<Resource<waitlistNotifyResponse>> waitlistNotify(int userId) {

        MutableLiveData<Resource<waitlistNotifyResponse>> liveData = new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (!token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        waitlistNotifyRequest request = new waitlistNotifyRequest(userId);

        apiService.waitlistNotify(token, request)
                .enqueue(new Callback<waitlistNotifyResponse>() {

                    @Override
                    public void onResponse(Call<waitlistNotifyResponse> call,
                                           Response<waitlistNotifyResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(Resource.success(response.body()));

                        } else {

                            liveData.postValue(Resource.error("Failed to Notify waitlist", response.code(),null));
                        }
                    }

                    @Override
                    public void onFailure(Call<waitlistNotifyResponse> call, Throwable t) {

                        liveData.postValue(Resource.error(t.getMessage(), 500,null));

                    }
                });

        return liveData;
    }


    //get pages
    public LiveData<Resource<pagesResponse>> pages(String slug) {

        MutableLiveData<Resource<pagesResponse>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        String userToken = SharedPref.getInstance(context).getToken();

        if (userToken != null && !userToken.startsWith("Bearer ")) {
            userToken = "Bearer " + userToken;
        }

        apiService.pages(userToken,slug)
                .enqueue(new Callback<pagesResponse>() {

                    @Override
                    public void onResponse(Call<pagesResponse> call,
                                           Response<pagesResponse> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            liveData.postValue(
                                    Resource.success(response.body())
                            );

                        } else {

                            liveData.postValue(
                                    Resource.error("Something went wrong",response.code(), null)
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<pagesResponse> call,
                                          Throwable t) {

                        liveData.postValue(
                                Resource.error(
                                        t.getMessage() != null
                                                ? t.getMessage()
                                                : "Network Error",
                                        500,
                                        null
                                )
                        );
                    }
                });

        return liveData;
    }


    //get unread counts
    public LiveData<Resource<countsResponse>> unreadCounts() {

        MutableLiveData<Resource<countsResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.unreadCounts(token).enqueue(new Callback<countsResponse>() {

            @Override
            public void onResponse(Call<countsResponse> call,
                                   Response<countsResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong",response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<countsResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }


    //mark chat
    public LiveData<Resource<markChatResponse>> markChat(Integer chatId) {

        MutableLiveData<Resource<markChatResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        markChatRequest request = new markChatRequest(chatId);

        apiService.markChat(token,request).enqueue(new Callback<markChatResponse>() {

            @Override
            public void onResponse(Call<markChatResponse> call,
                                   Response<markChatResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<markChatResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }


    //mark call
    public LiveData<Resource<markCallResponse>> markCall() {

        MutableLiveData<Resource<markCallResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        apiService.markCall(token).enqueue(new Callback<markCallResponse>() {

            @Override
            public void onResponse(Call<markCallResponse> call,
                                   Response<markCallResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<markCallResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }

    //mark Waitlist
    public LiveData<Resource<markWaitlistResponse>> markWaitlist() {

        MutableLiveData<Resource<markWaitlistResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        apiService.markWaitlist(token).enqueue(new Callback<markWaitlistResponse>() {

            @Override
            public void onResponse(Call<markWaitlistResponse> call,
                                   Response<markWaitlistResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<markWaitlistResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }



    //mark Notification
    public LiveData<Resource<markNotificationResponse>> markNotification() {

        MutableLiveData<Resource<markNotificationResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        apiService.markNotification(token).enqueue(new Callback<markNotificationResponse>() {

            @Override
            public void onResponse(Call<markNotificationResponse> call,
                                   Response<markNotificationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<markNotificationResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }



    //fcm token
    public LiveData<Resource<fcmTokenResponse>> fcmToken(String fcmToken) {

        MutableLiveData<Resource<fcmTokenResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        tokenRequest request = new tokenRequest(fcmToken);

        apiService.fcmToken(token,request).enqueue(new Callback<fcmTokenResponse>() {

            @Override
            public void onResponse(Call<fcmTokenResponse> call,
                                   Response<fcmTokenResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong",response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<fcmTokenResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }


    public LiveData<Resource<CreateOrderResponse>> createOrder(
            String amount,
            String apiKey,
            String apiSecret
    ) {

        MutableLiveData<Resource<CreateOrderResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        CreateOrderRequest request = new CreateOrderRequest(amount, apiKey, apiSecret);

        apiService.createOrder(token, request).enqueue(new Callback<CreateOrderResponse>() {

            @Override
            public void onResponse(Call<CreateOrderResponse> call,
                                   Response<CreateOrderResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<CreateOrderResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }


    public LiveData<Resource<RechargeResponse>> rechargeWallet(RechargeRequest request) {

        MutableLiveData<Resource<RechargeResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.recharge(token, request).enqueue(new Callback<RechargeResponse>() {

            @Override
            public void onResponse(Call<RechargeResponse> call,
                                   Response<RechargeResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Something went wrong",response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<RechargeResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }


    public LiveData<Resource<DeleteConversationResponse>> deleteConversation(int partnerId) {

        MutableLiveData<Resource<DeleteConversationResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        ConversationDeleteRequest request = new ConversationDeleteRequest(partnerId);

        apiService.deleteConversation(token, request).enqueue(new Callback<DeleteConversationResponse>() {

            @Override
            public void onResponse(Call<DeleteConversationResponse> call,
                                   Response<DeleteConversationResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    liveData.postValue(Resource.success(response.body()));

                } else {

                    liveData.postValue(Resource.error("Failed to delete conversation", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<DeleteConversationResponse> call, Throwable t) {

                liveData.postValue(
                        Resource.error(
                                t.getMessage() != null ? t.getMessage() : "Network Error",
                                500,
                                null
                        )
                );
            }
        });

        return liveData;
    }



    // pinned
    public LiveData<Resource<pinResponse>> pinned(int partnerId) {

        MutableLiveData<Resource<pinResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        pinRequest request = new pinRequest(partnerId);

        apiService.pinned(token, request).enqueue(new Callback<pinResponse>() {
            @Override
            public void onResponse(Call<pinResponse> call, Response<pinResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to pin conversation", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<pinResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }


    // Unpinned
    public LiveData<Resource<pinResponse>> unpinned(int partnerId) {

        MutableLiveData<Resource<pinResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }


        pinRequest request = new pinRequest(partnerId);

        apiService.unpinned(token, request).enqueue(new Callback<pinResponse>() {
            @Override
            public void onResponse(Call<pinResponse> call, Response<pinResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to Unpin conversation",response.code(), null));
                }
            }

            @Override
            public void onFailure(Call<pinResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }


    //  MUTE API
    public LiveData<Resource<muteResponse>> mute(int partnerId) {

        MutableLiveData<Resource<muteResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));


        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        muteRequest request = new muteRequest(partnerId);

        apiService.mute(token, request).enqueue(new Callback<muteResponse>() {
            @Override
            public void onResponse(Call<muteResponse> call, Response<muteResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to mute conversation", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<muteResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }


    //  UNMUTE API
    public LiveData<Resource<muteResponse>> unmute(int partnerId) {

        MutableLiveData<Resource<muteResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));


        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        muteRequest request = new muteRequest(partnerId);

        apiService.unmute(token, request).enqueue(new Callback<muteResponse>() {
            @Override
            public void onResponse(Call<muteResponse> call, Response<muteResponse> response) {

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to unmute conversation", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<muteResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",
                        500,
                        null
                ));
            }
        });

        return liveData;
    }



    // Bank details
    public LiveData<Resource<SaveBankResponse>> saveBank(BankRequest request) {

        MutableLiveData<Resource<SaveBankResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.bankDetails(token, request).enqueue(new Callback<SaveBankResponse>() {
            @Override
            public void onResponse(Call<SaveBankResponse> call, Response<SaveBankResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to save bank details", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<SaveBankResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error", 500,null
                ));
            }
        });

        return liveData;
    }

    //  Get Bank Details
//    public LiveData<Resource<BankDetailsResponse>> getBankDetails() {
//
//        MutableLiveData<Resource<BankDetailsResponse>> liveData = new MutableLiveData<>();
//        liveData.setValue(Resource.loading(null));
//
//        String token = SharedPref.getInstance(context).getToken();
//
//        if (token != null && !token.startsWith("Bearer ")) {
//            token = "Bearer " + token;
//        }
//
//
//        apiService.saveBank(token).enqueue(new Callback<BankDetailsResponse>() {
//            @Override
//            public void onResponse(Call<BankDetailsResponse> call, Response<BankDetailsResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    liveData.postValue(Resource.success(response.body()));
//                } else {
//                    liveData.postValue(Resource.error("Failed to fetch bank details", null));
//                }
//            }
//
//            @Override
//            public void onFailure(Call<BankDetailsResponse> call, Throwable t) {
//                liveData.postValue(Resource.error(
//                        t.getMessage() != null ? t.getMessage() : "Network Error", null
//                ));
//            }
//        });
//
//        return liveData;
//    }


    public LiveData<Resource<BankDetailsResponse>> getBankDetails() {

        MutableLiveData<Resource<BankDetailsResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.saveBank(token).enqueue(new Callback<BankDetailsResponse>() {
            @Override
            public void onResponse(Call<BankDetailsResponse> call, Response<BankDetailsResponse> response) {

                if (response.code() == 404) {
                    liveData.postValue(Resource.error("BANK_NOT_FOUND",response.code(), null));
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Failed to fetch bank details",500, null));
                }
            }

            @Override
            public void onFailure(Call<BankDetailsResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error", 500,null
                ));
            }
        });

        return liveData;
    }

    //  Withdraw
    public LiveData<Resource<WithdrawResponse>> withdraw(int amount) {

        MutableLiveData<Resource<WithdrawResponse>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        WithdrawRequest request = new WithdrawRequest(amount);


        String token = SharedPref.getInstance(context).getToken();

        if (token != null && !token.startsWith("Bearer ")) {
            token = "Bearer " + token;
        }

        apiService.withdraw(token, request).enqueue(new Callback<WithdrawResponse>() {
            @Override
            public void onResponse(Call<WithdrawResponse> call, Response<WithdrawResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(Resource.success(response.body()));
                } else {
                    liveData.postValue(Resource.error("Withdrawal failed", response.code(),null));
                }
            }

            @Override
            public void onFailure(Call<WithdrawResponse> call, Throwable t) {
                liveData.postValue(Resource.error(
                        t.getMessage() != null ? t.getMessage() : "Network Error",500, null
                ));
            }
        });

        return liveData;
    }








}
