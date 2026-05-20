package com.genz.genztalks.model.request;

import com.google.gson.annotations.SerializedName;

public class WithdrawRequest {

    @SerializedName("amount")
    private int amount;

    public WithdrawRequest(int amount) {
        this.amount = amount;
    }
}