package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class bundlesData {

    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("coins")
    private int coins;

    @SerializedName("price_inr")
    private String price;

    public bundlesData(){}

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCoins() {
        return coins;
    }

    public String getPrice() {
        return price;
    }
}
