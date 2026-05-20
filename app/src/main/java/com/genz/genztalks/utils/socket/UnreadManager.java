package com.genz.genztalks.utils.socket;

import java.util.HashMap;
import java.util.Map;

public class UnreadManager {

    private static final Map<String, Integer> unreadMap = new HashMap<>();

    public static synchronized void setUnreadMap(Map<String, Integer> map) {
        unreadMap.clear();
        unreadMap.putAll(map);
    }

    public static synchronized int getUnreadCount(String userId) {
        return unreadMap.getOrDefault(userId, 0);
    }

    public static synchronized void clearUnread(String userId) {
        unreadMap.put(userId, 0);
    }

    public static synchronized Map<String, Integer> getAll() {
        return new HashMap<>(unreadMap);
    }
}