package com.genz.genztalks.model.request;

public class CreateOrderRequest {

    private String amount;
    private String apiKey;
    private String apiSecret;

    public CreateOrderRequest(String amount, String apiKey, String apiSecret) {
        this.amount = amount;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
    }

    public String getAmount() { return amount; }
    public String getApiKey() { return apiKey; }
    public String getApiSecret() { return apiSecret; }
}