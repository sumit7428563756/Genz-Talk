package com.genz.genztalks.model.data;

import com.google.gson.annotations.SerializedName;

public class suggestData {

    @SerializedName("id")
    private Integer id;

    @SerializedName("full_name")
    private String fullName;

    @SerializedName("username")
    private String username;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("mutual_count")
    private Integer mutualCount;

    @SerializedName("suggestion_reason")
    private String suggestionReason;

    private boolean isFollowing = false;


    public suggestData() {
    }

    public Integer getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getSuggestionReason() {
        return suggestionReason;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public Integer getMutualCount() {
        return mutualCount;
    }

    public boolean isFollowing() { return isFollowing; }
    public void setFollowing(boolean following) { isFollowing = following; }
}
