package com.example.sipanela;

public class NotificationItem {
    private final String ticketId;
    private final String statusBadgeText;
    private final int statusBadgeBgDrawableRes;
    private final int statusBadgeTextColor;
    private final String timestamp;
    private final boolean isUnread;
    private final String title;
    private final String description;

    public NotificationItem(String ticketId, String statusBadgeText, int statusBadgeBgDrawableRes, int statusBadgeTextColor, String timestamp, boolean isUnread, String title, String description) {
        this.ticketId = ticketId;
        this.statusBadgeText = statusBadgeText;
        this.statusBadgeBgDrawableRes = statusBadgeBgDrawableRes;
        this.statusBadgeTextColor = statusBadgeTextColor;
        this.timestamp = timestamp;
        this.isUnread = isUnread;
        this.title = title;
        this.description = description;
    }

    public String getTicketId() { return ticketId; }
    public String getStatusBadgeText() { return statusBadgeText; }
    public int getStatusBadgeBgDrawableRes() { return statusBadgeBgDrawableRes; }
    public int getStatusBadgeTextColor() { return statusBadgeTextColor; }
    public String getTimestamp() { return timestamp; }
    public boolean isUnread() { return isUnread; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
}
