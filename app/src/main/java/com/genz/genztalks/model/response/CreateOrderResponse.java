package com.genz.genztalks.model.response;


import com.google.gson.annotations.SerializedName;

public class CreateOrderResponse {

    @SerializedName("id")
    private String order_id;

    @SerializedName("amount")
    private int amount;

    @SerializedName("currency")
    private String currency;

    @SerializedName("status")
    private String status;

    public String getOrderId() {
        return order_id;
    }

    public int getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }
}