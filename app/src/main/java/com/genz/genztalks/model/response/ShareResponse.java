package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.shareData;
import com.google.gson.annotations.SerializedName;

public class ShareResponse {

    @SerializedName("message")
    private String messages;

    @SerializedName("share")
    private shareData share;

    public ShareResponse(){}

    public shareData getShare(){return share;}

    public  String getMessages(){return messages;}

}
