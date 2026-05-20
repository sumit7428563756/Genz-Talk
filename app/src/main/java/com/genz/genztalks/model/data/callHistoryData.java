package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class callHistoryData {

    @SerializedName("id")
    private int id;

    @SerializedName("call_type")
    private String callType;

    @SerializedName("status")
    private String status;

    @SerializedName("duration_seconds")
    private int durationSeconds;

    @SerializedName("earnings_coins")
    private String earningsCoins;

    @SerializedName("note")
    private String creatorNote;

    @SerializedName("started_at")
    private String startedAt;

    @SerializedName("ended_at")
    private String endedAt;

    @SerializedName("caller_id")
    private int callerId;

    @SerializedName("caller_name")
    private String callerName;

    @SerializedName("user_rating")
    private String rating;


    @SerializedName("user_feedback")
    private String feedback;

    @SerializedName("source")
    private String source;

    @SerializedName("caller_username")
    private String callerUsername;

    @SerializedName("caller_avatar")
    private String callerAvatar;

    @SerializedName("receiver_id")
    private int receiverId;

    @SerializedName("call_id")
    private int getCallId;

    @SerializedName("receiver_name")
    private String receiverName;

    @SerializedName("receiver_username")
    private String receiverUsername;

    @SerializedName("receiver_avatar")
    private String receiverAvatar;


    public int getId() {
        return id;
    }

    public String getCallType() {
        return callType;
    }

    public String getStatus() {
        return status;
    }

    public String getSource(){return source;}

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getCallId() {
        return getCallId;
    }

    public String getEarningsCoins() {
        return earningsCoins;
    }

    public String getCreatorNote() {
        return creatorNote;
    }

    public String getStartedAt() {
        return startedAt;
    }

    public String getEndedAt() {
        return endedAt;
    }

    public String getCallerName() {
        return callerName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getCallerUsername() {
        return callerUsername;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public String getCallerAvatar(){return callerAvatar;}

    public String getReceiverAvatar() {
        return receiverAvatar;
    }

    public String getFeedback() {
        return feedback;
    }


    public String getRating() {
        return rating;
    }
}