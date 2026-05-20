package com.genz.genztalks.model.request;

public class feedbackRequest {

    private int fav_id;
    private String message;
    private int rating;

    public feedbackRequest(int fav_id, String message, int rating) {
        this.fav_id = fav_id;
        this.message = message;
        this.rating = rating;
    }

    public int getFav_id() {
        return fav_id;
    }

    public String getMessage() {
        return message;
    }

    public int getRating() {
        return rating;
    }
}