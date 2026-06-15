package com.bloodfinder.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class EligibilityChecker {
    public static final int COOLDOWN_DAYS = 56;

    /**
     * Checks if the donor is eligible to donate blood on the current date based on their last donation date.
     */
    public static boolean isEligible(LocalDate lastDonationDate, LocalDate currentDate) {
        if (lastDonationDate == null) {
            return true;
        }
        long daysSinceLastDonation = ChronoUnit.DAYS.between(lastDonationDate, currentDate);
        return daysSinceLastDonation >= COOLDOWN_DAYS;
    }

    /**
     * Returns the remaining days before the donor becomes eligible again.
     */
    public static long getDaysRemaining(LocalDate lastDonationDate, LocalDate currentDate) {
        if (lastDonationDate == null) {
            return 0;
        }
        long daysSinceLastDonation = ChronoUnit.DAYS.between(lastDonationDate, currentDate);
        long remaining = COOLDOWN_DAYS - daysSinceLastDonation;
        return remaining > 0 ? remaining : 0;
    }
}
