package com.genz.genztalks.model.data;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;

import java.lang.reflect.Type;

@JsonAdapter(MediaData.MediaDataAdapter.class)
public class MediaData {

    @SerializedName(value = "type", alternate = {"media_type", "mime_type", "mimeType"})
    private String type;

    @SerializedName(value = "url", alternate = {"media_url", "mediaUrl", "file_url", "fileUrl", "path", "media"})
    private String url;

    @SerializedName(value = "thumbnail", alternate = {"thumb", "thumbnail_url", "thumb_url"})
    private String thumbnail;

    @SerializedName("width")
    private Integer width;

    @SerializedName("height")
    private Integer height;


    public String getType() {
        return type;
    }

    public String getUrl() {
        // Some APIs return only thumbnail/preview for image items.
        return (url == null || url.trim().isEmpty()) ? thumbnail : url;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public Integer getWidth() {
        return width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public void setType(String type) {
        this.type = type;
    }

    public static class MediaDataAdapter implements JsonDeserializer<MediaData> {
        @Override
        public MediaData deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            MediaData mediaData = new MediaData();

            if (json == null || json.isJsonNull()) {
                return mediaData;
            }

            if (json.isJsonPrimitive()) {
                // Supports APIs that return media arrays as plain URL strings.
                mediaData.setUrl(json.getAsString());
                return mediaData;
            }

            if (json.isJsonObject()) {
                JsonObject obj = json.getAsJsonObject();
                mediaData.setType(readString(obj, "type", "media_type", "mime_type", "mimeType"));
                mediaData.setUrl(readString(obj, "url", "media_url", "mediaUrl", "file_url", "fileUrl", "path", "media", "file", "source"));
                mediaData.setThumbnail(readString(obj, "thumbnail", "thumb", "thumbnail_url", "thumb_url", "preview", "poster"));
            }

            return mediaData;
        }

        private String readString(JsonObject obj, String... keys) {
            for (String key : keys) {
                if (obj.has(key) && !obj.get(key).isJsonNull()) {
                    JsonElement value = obj.get(key);
                    if (value.isJsonPrimitive()) {
                        return value.getAsString();
                    }
                    if (value.isJsonObject()) {
                        JsonObject nested = value.getAsJsonObject();
                        String nestedUrl = readString(nested, "url", "media_url", "file_url", "path", "src", "href");
                        if (nestedUrl != null && !nestedUrl.trim().isEmpty()) {
                            return nestedUrl;
                        }
                    }
                }
            }
            return null;
        }
    }

}