package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.favSearchData;
import com.genz.genztalks.model.data.searchData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class favSearchResponse {


    @SerializedName("suggestions")
    private List<favSearchData> favSearchData;

    public favSearchResponse() {
    }

    public List<favSearchData> getFavSearchData() {
        return favSearchData;
    }


}
