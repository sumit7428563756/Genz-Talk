package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class requirementsData {

    @SerializedName("fav_questions")
    private List<String> favQuestions;

    @SerializedName("fav_submission_fee")
    private FeeData feeData;

    public requirementsData(){}

    public FeeData getFeeData() {
        return feeData;
    }

    public List<String> getFavQuestions() {
        return favQuestions;
    }
}
