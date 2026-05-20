package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class myMembershipData {

    @SerializedName("id")
    private int id;


    @SerializedName("user_id")
    private int userId;


    @SerializedName("bundle_id")
    private int bundleId;


    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("duration_days")
    private int durationDays;


    @SerializedName("is_active")
    private int isActive;

    @SerializedName("is_paused")
    private int isPaused;


    @SerializedName("remaining_seconds")
    private int remainingSeconds;



    @SerializedName("start_date")
    private String startDate;


    @SerializedName("expiry_date")
    private String expiryDate;

    @SerializedName("price_coins")
    private String priceCoins;



    public int getId() {
        return id;
    }

    public int getBundleId() {
        return bundleId;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getStartDate() {
        return startDate;
    }


    public String getExpiryDate() {
        return expiryDate;
    }

    public String getPriceCoins() {
        return priceCoins;
    }

    public int getIsPaused() {
        return isPaused;
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public void setIsPaused(int isPaused) {
        this.isPaused = isPaused;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }
}
