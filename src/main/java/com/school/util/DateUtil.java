package com.school.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Utility for date formatting, parsing, and arithmetic.
 */
public final class DateUtil {
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DISPLAY_DATE_FORMAT = "dd-MMM-yyyy";
    public static final String DISPLAY_DATETIME_FORMAT = "dd-MMM-yyyy HH:mm";

    private DateUtil() {}

    public static String formatDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DISPLAY_DATE_FORMAT).format(date);
    }

    public static String formatIsoDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat(DATE_FORMAT).format(date);
    }

    public static String formatDateTime(Timestamp timestamp) {
        if (timestamp == null) return "";
        return new SimpleDateFormat(DISPLAY_DATETIME_FORMAT).format(timestamp);
    }

    public static Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        try {
            java.util.Date parsed = new SimpleDateFormat(DATE_FORMAT).parse(dateStr.trim());
            return new Date(parsed.getTime());
        } catch (ParseException e) {
            try {
                java.util.Date parsed = new SimpleDateFormat(DISPLAY_DATE_FORMAT).parse(dateStr.trim());
                return new Date(parsed.getTime());
            } catch (ParseException ex) {
                return null;
            }
        }
    }

    public static Date today() {
        return Date.valueOf(LocalDate.now());
    }

    public static long daysBetween(Date from, Date to) {
        if (from == null || to == null) return 0;
        return ChronoUnit.DAYS.between(from.toLocalDate(), to.toLocalDate()) + 1;
    }
}
