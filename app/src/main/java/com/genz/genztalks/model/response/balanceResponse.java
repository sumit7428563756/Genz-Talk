package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class balanceResponse {

    @SerializedName("coin_balance")
    private String coinBalance;


    @SerializedName("total_call_earnings")
    private String totalEarning;


    public balanceResponse(){}

    public String getCoinBalance() {
        return coinBalance;
    }

    public String getTotalEarning(){return totalEarning;}
}
