package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class markChatRequest {

    @SerializedName("other_id")
    private int chatId;

    public markChatRequest(int chatId) {
        this.chatId = chatId;
    }

    public int getChatId() {
        return chatId;
    }

}
