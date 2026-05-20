package com.genz.genztalks.model.response;

import com.genz.genztalks.model.data.notificationData;
import com.genz.genztalks.model.data.profileData;
import com.genz.genztalks.model.data.waitlistData;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class NotificationResponse {

    @SerializedName("notifications")
    private List<notificationData> notifications;

    @SerializedName("waitlist")
    private List<waitlistData> waitlist;

    @SerializedName("waitlist_count")
    private int waitlistCount;

    @SerializedName("unread_count")
    private int unreadCount;

    public NotificationResponse(){
    }

    public List<notificationData> getNotifications() {
        return notifications;
    }


    public List<waitlistData> getWaitlist() {
        return waitlist;
    }

    public int getWaitlistCount() {
        return waitlistCount;
    }

    public int getUnreadCount() {
        return unreadCount;
    }
}
