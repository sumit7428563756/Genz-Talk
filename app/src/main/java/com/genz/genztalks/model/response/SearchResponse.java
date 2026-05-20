package com.genz.genztalks.model.response;


import com.genz.genztalks.model.data.searchData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SearchResponse {

  @SerializedName("users")
    private List<searchData> users;

  public SearchResponse(){}

    public List<searchData> getUsers(){return users;}

}
