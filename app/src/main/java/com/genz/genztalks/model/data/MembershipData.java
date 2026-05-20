package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class MembershipData {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("duration_days")
    private int durationDays;

    @SerializedName("price_coins")
    private String priceCoins;

    @SerializedName("is_active")
    private int isActive;

    @SerializedName("created_at")
    private String createdAt;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public String getPriceCoins() {
        return priceCoins;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}