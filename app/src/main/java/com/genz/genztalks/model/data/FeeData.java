package com.genz.genztalks.model.data;


import com.google.gson.annotations.SerializedName;

public class FeeData {

    @SerializedName("amount")
    private double amount;

    @SerializedName("currency")
    private String currency;

    public double getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}