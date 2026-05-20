package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class primarySender {

    @SerializedName("name")
    private String name;

    @SerializedName("avatar")
    private String avatar;

    public String getName() { return name; }
    public String getAvatar() { return avatar; }
}
