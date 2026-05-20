package com.genz.genztalks.model.response;

import com.google.gson.annotations.SerializedName;

public class RechargeResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private Data data;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Data getData() {
        return data;
    }

    public static class Data {

        @SerializedName("coins_added")
        private int coinsAdded;

        @SerializedName("new_balance")
        private int newBalance;

        public int getCoinsAdded() {
            return coinsAdded;
        }

        public int getNewBalance() {
            return newBalance;
        }
    }
}