package com.bloodfinder.model;

import java.time.LocalDateTime;

public class Notification {
    private int id;
    private int donorId;
    private int requestId;
    private String message;
    private boolean isRead;
    private LocalDateTime timestamp;

    public Notification() {}

    public Notification(int id, int donorId, int requestId, String message, boolean isRead, LocalDateTime timestamp) {
        this.id = id;
        this.donorId = donorId;
        this.requestId = requestId;
        this.message = message;
        this.isRead = isRead;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDonorId() {
        return donorId;
    }

    public void setDonorId(int donorId) {
        this.donorId = donorId;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
