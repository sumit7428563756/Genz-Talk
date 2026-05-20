package com.genz.genztalks.utils.socket;

import android.net.Uri;

import com.genz.genztalks.utils.local.MessageType;


public class ChatMessage {

    public boolean isSender;
    public String text;
    public String mediaUrl;

    public String thumbnail;
    public Uri localUri;
    public String time;
    public MessageType type;
    public String extra;

    public int messageId;
    public String status;

    public ChatMessage(boolean isSender, String text, String mediaUrl,String thumbnail, Uri localUri,
                       String time, MessageType type, String extra,
                       int messageId, String status) {
        this.isSender = isSender;
        this.text = text;
        this.mediaUrl = mediaUrl;
        this.thumbnail = thumbnail;
        this.localUri = localUri;
        this.time = time;
        this.type = type;
        this.extra = extra;
        this.messageId = messageId;
        this.status = status;
    }


    public boolean isSender() { return isSender; }
    public String getText() { return text; }
    public String getMediaUrl() { return mediaUrl; }

    public String getThumbnail() {
        return thumbnail;
    }

    public Uri getLocalUri() { return localUri; }
    public String getTime() { return time; }
    public MessageType getType() { return type; }
    public String getExtra() { return extra; }
    public int getMessageId() { return messageId; }
    public String getStatus() { return status; }

    // ---------- Setters ----------
    public void setStatus(String status) { this.status = status; }
    public void setMessageId(int messageId) { this.messageId = messageId; }
    public void setMediaUrl(String mediaUrl) { this.mediaUrl = mediaUrl; }
}
