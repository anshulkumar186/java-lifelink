package com.lifelink.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Server-side validation helpers shared across Servlet controllers.
 */
public final class ValidationUtil {

    public static final List<String> BLOOD_GROUPS = Collections.unmodifiableList(
            Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    );
    public static final Set<String> BLOOD_GROUP_SET = Collections.unmodifiableSet(new HashSet<>(BLOOD_GROUPS));
    public static final Set<String> GENDERS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("MALE", "FEMALE", "OTHER"))
    );
    public static final Set<String> AVAILABILITY = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("AVAILABLE", "UNAVAILABLE"))
    );
    public static final Set<String> URGENCIES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("NORMAL", "URGENT", "CRITICAL"))
    );
    public static final Set<String> REQUEST_STATUSES = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("PENDING", "APPROVED", "FULFILLED", "REJECTED", "CANCELLED"))
    );

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$|^[0-9]{10,15}$");

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.length() <= 120 && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String digits = phone.replaceAll("[\\s\\-()+]", "");
        return PHONE_PATTERN.matcher(digits).matches();
    }

    public static String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("[\\s\\-()+]", "");
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8 && password.length() <= 100;
    }

    public static boolean isValidBloodGroup(String bloodGroup) {
        return bloodGroup != null && BLOOD_GROUP_SET.contains(bloodGroup.trim().toUpperCase());
    }

    public static boolean isValidGender(String gender) {
        return gender != null && GENDERS.contains(gender.trim().toUpperCase());
    }

    public static boolean isValidAvailability(String status) {
        return status != null && AVAILABILITY.contains(status.trim().toUpperCase());
    }

    public static boolean isValidUrgency(String urgency) {
        return urgency != null && URGENCIES.contains(urgency.trim().toUpperCase());
    }

    public static boolean isValidRequestStatus(String status) {
        return status != null && REQUEST_STATUSES.contains(status.trim().toUpperCase());
    }

    public static Integer parseIntInRange(String value, int min, int max) {
        if (isBlank(value)) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return (parsed >= min && parsed <= max) ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parsePositiveInt(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed > 0 ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseDoubleInRange(String value, double min, double max) {
        if (isBlank(value)) {
            return null;
        }
        try {
            double parsed = Double.parseDouble(value.trim());
            return (parsed >= min && parsed <= max) ? parsed : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static LocalDate parseDate(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static boolean maxLen(String value, int max) {
        return value == null || value.length() <= max;
    }
}
