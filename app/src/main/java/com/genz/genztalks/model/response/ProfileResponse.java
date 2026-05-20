package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.SignupData;
import com.genz.genztalks.model.data.profileData;
import com.google.gson.annotations.SerializedName;

public class ProfileResponse {

    @SerializedName("user")
    private profileData userProfile;

    public ProfileResponse(){
    }

    public profileData getUserProfile(){return userProfile;}
}
