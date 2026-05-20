package com.genz.genztalks.utils;


import android.os.Parcel;
import android.os.Parcelable;

public class MediaItem implements Parcelable {
    private String uri;
    private String type;

    public MediaItem(String uri, String type) {
        this.uri = uri;
        this.type = type;
    }

    protected MediaItem(Parcel in) {
        uri = in.readString();
        type = in.readString();
    }

    public static final Creator<MediaItem> CREATOR = new Creator<MediaItem>() {
        @Override
        public MediaItem createFromParcel(Parcel in) {
            return new MediaItem(in);
        }

        @Override
        public MediaItem[] newArray(int size) {
            return new MediaItem[size];
        }
    };

    public String getUri() {
        return uri;
    }

    public String getType() {
        return type;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(uri);
        parcel.writeString(type);
    }
}

