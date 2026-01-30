package com.example.appflower;

import java.util.LinkedList;
import java.util.Queue;

public class NotificationManager {
    public static class SellerNotification {
        private String title;
        private String message;
        private String timestamp;

        public SellerNotification(String title, String message, String timestamp) {
            this.title = title;
            this.message = message;
            this.timestamp = timestamp;
        }

        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public String getTimestamp() { return timestamp; }
    }

    private static Queue<SellerNotification> pendingNotifications = new LinkedList<>();

    public static void addNotification(String title, String message) {
        String time = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());
        pendingNotifications.add(new SellerNotification(title, message, time));
    }

    public static SellerNotification pollNotification() {
        return pendingNotifications.poll();
    }

    public static boolean hasNotifications() {
        return !pendingNotifications.isEmpty();
    }
}
