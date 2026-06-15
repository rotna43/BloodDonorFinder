package com.bloodfinder.enums;

public enum RequestStatus {
    PENDING("Pending"),
    MATCHED("Matched"),
    FULFILLED("Fulfilled"),
    CANCELLED("Cancelled");

    private final String displayName;

    RequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RequestStatus fromDisplayName(String name) {
        for (RequestStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(name) || status.name().equalsIgnoreCase(name)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown request status: " + name);
    }
}
