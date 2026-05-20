package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class DeleteResponse {

    @SerializedName("message")
    private String message;

    @SerializedName("deleted")
    private Boolean deleted;

    public DeleteResponse(){}

    public String getMessage(){return message;}


    public Boolean getDeleted(){return deleted;}

}
