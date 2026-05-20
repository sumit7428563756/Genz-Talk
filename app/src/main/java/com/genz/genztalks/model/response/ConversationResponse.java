package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.conversationData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ConversationResponse {

    @SerializedName("conversations")
    private List<conversationData> conversationData;

    public ConversationResponse(){}

    public List<conversationData> getConversationData() {
        return conversationData;
    }
}
