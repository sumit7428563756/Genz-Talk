package com.genz.genztalks.model.data;

import android.content.Intent;

import com.google.gson.annotations.SerializedName;

public class latestData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("name")
    private String name;

    @SerializedName("avatar")
    private String avatar;

    public latestData(){}

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAvatar() {
        return avatar;
    }
}
