package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.pageData;
import com.google.gson.annotations.SerializedName;

public class pagesResponse {

    @SerializedName("success")
    private boolean success;

    @SerializedName("page")
    private pageData pageData;

    public pagesResponse(){}

    public boolean isSuccess() {
        return success;
    }

    public pageData getPageData() {
        return pageData;
    }
}
