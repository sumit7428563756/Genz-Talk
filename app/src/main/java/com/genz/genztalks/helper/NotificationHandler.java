package com.genz.genztalks.helper;

import androidx.lifecycle.MutableLiveData;

public class NotificationHandler {

    private static final NotificationHandler instance = new NotificationHandler();

    // MutableLiveData to store pending notification title
    public MutableLiveData<String> pendingNotificationTitle = new MutableLiveData<>(null);

    public MutableLiveData<String> incomingMessage = new MutableLiveData<>();
    public MutableLiveData<Integer> missedCall = new MutableLiveData<>();
    public MutableLiveData<String> generalNotification = new MutableLiveData<>();

    // Private constructor
    private NotificationHandler() { }

    // Singleton accessor
    public static NotificationHandler getInstance() {
        return instance;
    }
}
