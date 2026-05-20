package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.chatData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ChatHistoryResponse {

    @SerializedName("messages")
    private List<chatData>  chatData;

    public ChatHistoryResponse(){}

    public List<chatData> getChatData() {
        return chatData;
    }
}
