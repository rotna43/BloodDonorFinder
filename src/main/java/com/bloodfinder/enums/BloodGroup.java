package com.bloodfinder.enums;

public enum BloodGroup {
    A_PLUS("A+"),
    A_MINUS("A-"),
    B_PLUS("B+"),
    B_MINUS("B-"),
    AB_PLUS("AB+"),
    AB_MINUS("AB-"),
    O_PLUS("O+"),
    O_MINUS("O-");

    private final String displayName;

    BloodGroup(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static BloodGroup fromDisplayName(String name) {
        for (BloodGroup bg : values()) {
            if (bg.displayName.equalsIgnoreCase(name) || bg.name().equalsIgnoreCase(name)) {
                return bg;
            }
        }
        throw new IllegalArgumentException("Unknown blood group: " + name);
    }

    /**
     * Checks if this blood group (as a recipient) can receive from the donor's blood group.
     */
    public boolean isCompatibleRecipientOf(BloodGroup donorGroup) {
        if (this == AB_PLUS) return true; // Universal recipient
        if (donorGroup == O_MINUS) return true; // Universal donor

        switch (this) {
            case A_PLUS:
                return donorGroup == A_PLUS || donorGroup == A_MINUS || donorGroup == O_PLUS;
            case A_MINUS:
                return donorGroup == A_MINUS;
            case B_PLUS:
                return donorGroup == B_PLUS || donorGroup == B_MINUS || donorGroup == O_PLUS;
            case B_MINUS:
                return donorGroup == B_MINUS;
            case AB_MINUS:
                return donorGroup == AB_MINUS || donorGroup == A_MINUS || donorGroup == B_MINUS;
            case O_PLUS:
                return donorGroup == O_PLUS;
            case O_MINUS:
                return false; // Only O- can donate to O-, handled by the top check
            default:
                return false;
        }
    }
}
