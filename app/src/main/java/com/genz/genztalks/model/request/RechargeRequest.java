package com.genz.genztalks.model.request;

public class RechargeRequest {

    private String status;
    private String message;
    private Data data;

    public RechargeRequest(String status, String message, Data data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public static class Data {
        private String tableName;
        private String action;
        private String userId;
        private String duration;
        private String price;
        private String packageId;
        private String createdAt;
        private String transactionId;

        public Data(String tableName, String action, String userId,
                    String duration, String price, String packageId,
                    String createdAt, String transactionId) {
            this.tableName = tableName;
            this.action = action;
            this.userId = userId;
            this.duration = duration;
            this.price = price;
            this.packageId = packageId;
            this.createdAt = createdAt;
            this.transactionId = transactionId;
        }
    }
}