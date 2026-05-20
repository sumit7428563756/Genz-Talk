package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.suggestData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SuggestResponse {

    @SerializedName("suggestions")
    private List<suggestData> suggestions;

    public SuggestResponse(){
    }

    public List<suggestData> getSuggestions() {
        return suggestions;
    }
}
