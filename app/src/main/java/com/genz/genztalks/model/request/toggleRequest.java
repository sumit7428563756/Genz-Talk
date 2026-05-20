package com.genz.genztalks.model.request;

public class toggleRequest {
    private String status;

    public toggleRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
