package com.bloodfinder.enums;

public enum EmergencyLevel {
    LOW("Low"),
    MEDIUM("Medium"),
    CRITICAL("Critical");

    private final String displayName;

    EmergencyLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static EmergencyLevel fromDisplayName(String name) {
        for (EmergencyLevel level : values()) {
            if (level.displayName.equalsIgnoreCase(name) || level.name().equalsIgnoreCase(name)) {
                return level;
            }
        }
        throw new IllegalArgumentException("Unknown emergency level: " + name);
    }
}
