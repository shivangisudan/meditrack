package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Date and slot helpers shared by the services and the console. */
public final class DateUtil {

    private DateUtil() {
        // utility class
    }

    public static LocalDateTime parseDateTime(String text) {
        if (text == null) {
            throw new InvalidDataException("Date/time must not be null", null, "slot");
        }
        String value = text.trim();
        for (java.time.format.DateTimeFormatter formatter : new java.time.format.DateTimeFormatter[]{
                Constants.DATE_TIME_FORMAT, Constants.ISO_FORMAT}) {
            try {
                return LocalDateTime.parse(value, formatter);
            } catch (DateTimeParseException ignored) {
                // try the next supported pattern
            }
        }
        try {
            return LocalDate.parse(value, Constants.DATE_FORMAT).atTime(Constants.CLINIC_OPEN_HOUR, 0);
        } catch (DateTimeParseException ex) {
            throw new InvalidDataException(
                    "Could not parse date/time '" + value + "'. Use dd-MM-yyyy HH:mm", ex, "slot");
        }
    }

    public static LocalDateTime parseIso(String text) {
        try {
            return LocalDateTime.parse(text.trim(), Constants.ISO_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new InvalidDataException("Could not parse timestamp '" + text + "'", ex, "slot");
        }
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(Constants.DATE_TIME_FORMAT);
    }

    public static String formatIso(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(Constants.ISO_FORMAT);
    }

    public static boolean isFuture(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    /** Rounds up to the next slot boundary, e.g. 09:07 becomes 09:30 with 30 minute slots. */
    public static LocalDateTime roundUpToSlot(LocalDateTime dateTime) {
        int minutes = dateTime.getMinute();
        int remainder = minutes % Constants.SLOT_MINUTES;
        LocalDateTime truncated = dateTime.withSecond(0).withNano(0);
        if (remainder == 0) {
            return truncated;
        }
        return truncated.plusMinutes(Constants.SLOT_MINUTES - remainder);
    }

    /**
     * Slot number inside the clinic day, counting from opening time: 09:00 is slot 0,
     * 09:30 is slot 1. The long from {@link java.time.Duration} is narrowed with an
     * explicit cast because a clinic day has far fewer than 2^31 minutes.
     */
    public static int slotNumber(LocalDateTime slot) {
        long minutesFromOpen = java.time.Duration.between(
                slot.toLocalDate().atTime(Constants.CLINIC_OPEN_HOUR, 0), slot).toMinutes();
        return (int) (minutesFromOpen / Constants.SLOT_MINUTES);
    }

    public static boolean isWithinClinicHours(LocalDateTime slot) {
        LocalTime time = slot.toLocalTime();
        return !time.isBefore(LocalTime.of(Constants.CLINIC_OPEN_HOUR, 0))
                && time.isBefore(LocalTime.of(Constants.CLINIC_CLOSE_HOUR, 0));
    }

    public static LocalDateTime endOf(LocalDateTime slot) {
        return slot.plusMinutes(Constants.SLOT_MINUTES);
    }

    public static boolean sameDay(LocalDateTime a, LocalDateTime b) {
        return a != null && b != null && a.toLocalDate().equals(b.toLocalDate());
    }
}
