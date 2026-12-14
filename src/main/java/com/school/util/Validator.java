package com.school.util;

import com.school.exception.ValidationException;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.regex.Pattern;

/**
 * Validation utility for input sanitization and business rules verification.
 */
public final class Validator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{7,15}$");
    private static final Pattern ROLL_NO_PATTERN = Pattern.compile("^[A-Za-z0-9-_]{2,20}$");
    private static final Pattern EMP_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9-_]{2,20}$");

    private Validator() {}

    public static void requireNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required and cannot be empty.");
        }
    }

    public static void validateEmail(String email) {
        requireNonEmpty(email, "Email address");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email address format: " + email);
        }
    }

    public static void validatePhone(String phone) {
        requireNonEmpty(phone, "Phone number");
        String sanitized = phone.trim().replaceAll("[\\s()-]", "");
        if (!PHONE_PATTERN.matcher(sanitized).matches()) {
            throw new ValidationException("Invalid phone number format: " + phone + ". Must contain 7 to 15 digits.");
        }
    }

    public static void validateRollNo(String rollNo) {
        requireNonEmpty(rollNo, "Roll Number");
        if (!ROLL_NO_PATTERN.matcher(rollNo.trim()).matches()) {
            throw new ValidationException("Roll number can only contain letters, numbers, hyphens, and underscores (2-20 characters).");
        }
    }

    public static void validateEmpCode(String empCode) {
        requireNonEmpty(empCode, "Employee Code");
        if (!EMP_CODE_PATTERN.matcher(empCode.trim()).matches()) {
            throw new ValidationException("Employee Code can only contain letters, numbers, hyphens, and underscores (2-20 characters).");
        }
    }

    public static void validatePositiveAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
    }

    public static void validateNonNegativeAmount(BigDecimal amount, String fieldName) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException(fieldName + " cannot be negative.");
        }
    }

    public static void validateMark(BigDecimal mark, int maxMarks) {
        if (mark == null) {
            throw new ValidationException("Marks obtained cannot be empty.");
        }
        if (mark.compareTo(BigDecimal.ZERO) < 0 || mark.compareTo(BigDecimal.valueOf(maxMarks)) > 0) {
            throw new ValidationException("Marks must be between 0 and " + maxMarks + ". Found: " + mark);
        }
    }

    public static void validateDateRange(Date fromDate, Date toDate) {
        if (fromDate == null || toDate == null) {
            throw new ValidationException("Both start date and end date are required.");
        }
        if (fromDate.after(toDate)) {
            throw new ValidationException("Start date cannot be after end date.");
        }
    }
}
