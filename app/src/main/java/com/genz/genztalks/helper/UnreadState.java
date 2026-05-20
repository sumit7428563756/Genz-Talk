package com.genz.genztalks.helper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class UnreadState {

    private static final MutableLiveData<Integer> chat = new MutableLiveData<>(0);
    private static final MutableLiveData<Integer> notifications = new MutableLiveData<>(0);
    private static final MutableLiveData<Integer> calls = new MutableLiveData<>(0);

    public static LiveData<Integer> getChat() {
        return chat;
    }

    public static LiveData<Integer> getNotifications() {
        return notifications;
    }

    public static LiveData<Integer> getCalls() {
        return calls;
    }

    public static void setChat(int count) {
        chat.postValue(count); // keep postValue
    }

    public static int getCurrentChat() {
        return chat.getValue() != null ? chat.getValue() : 0;
    }

    public static void setNotification(int count) {
        notifications.postValue(count);
    }

    public static int getCurrentNotification() {
        return notifications.getValue() != null ? notifications.getValue() : 0;
    }

    public static void setCalls(int count) {
        calls.setValue(count);
    }
}