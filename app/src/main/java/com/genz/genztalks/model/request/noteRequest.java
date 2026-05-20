package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class noteRequest {

    @SerializedName("other_user_id")
    private int otherUserId;

    @SerializedName("note")
    private String note;

    @SerializedName("call_id")
    private int callId;

    public noteRequest(int otherUserId, String note, int callId) {
        this.otherUserId = otherUserId;
        this.note = note;
        this.callId = callId;
    }
}