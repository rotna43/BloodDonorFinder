package com.bloodfinder.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\s\\-()]{7,15}$");

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isValidPhone(String phone) {
        if (isEmpty(phone)) return false;
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidLatitude(double lat) {
        return lat >= -90.0 && lat <= 90.0;
    }

    public static boolean isValidLongitude(double lng) {
        return lng >= -180.0 && lng <= 180.0;
    }

    public static boolean isPositive(int val) {
        return val > 0;
    }
    
    public static boolean isValidCoordinates(String latStr, String lngStr) {
        try {
            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lngStr);
            return isValidLatitude(lat) && isValidLongitude(lng);
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
