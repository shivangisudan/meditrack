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

    /**
     * Parses a date and time typed by the user, accepting the console format and ISO.
     *
     * @param text e.g. {@code 15-12-2026 10:00}
     * @return the parsed moment
     */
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

    /**
     * Parses a timestamp in the ISO format used by the CSV files.
     *
     * @param text e.g. {@code 2026-12-15T10:00}
     * @return the parsed moment
     */
    public static LocalDateTime parseIso(String text) {
        try {
            return LocalDateTime.parse(text.trim(), Constants.ISO_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new InvalidDataException("Could not parse timestamp '" + text + "'", ex, "slot");
        }
    }

    /**
     * Formats a moment for the console and the CSV files.
     *
     * @param dateTime the moment, may be null
     * @return the formatted text, empty when the moment is null
     */
    public static String format(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(Constants.DATE_TIME_FORMAT);
    }

    /**
     * Formats a moment in the ISO style used by the CSV files.
     *
     * @param dateTime the moment, may be null
     * @return the formatted text, empty when the moment is null
     */
    public static String formatIso(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(Constants.ISO_FORMAT);
    }

    /**
     * Says whether a moment is still ahead of now.
     *
     * @param dateTime the moment to check
     * @return true when it is in the future
     */
    public static boolean isFuture(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }

    /** Rounds up to the next slot boundary, e.g. 09:07 becomes 09:30 with 30 minute slots. */
    /**
     * Rounds up to the next slot boundary, e.g. 09:07 becomes 09:30 with 30 minute slots.
     *
     * @param dateTime the moment to round
     * @return the start of the next slot
     */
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
    /**
     * Slot number inside the clinic day, counting from opening time: 09:00 is slot 0,
     * 09:30 is slot 1. The long from {@link java.time.Duration} is narrowed with an
     * explicit cast because a clinic day has far fewer than 2^31 minutes.
     *
     * @param slot the moment inside the clinic day
     * @return the slot number
     */
    public static int slotNumber(LocalDateTime slot) {
        long minutesFromOpen = java.time.Duration.between(
                slot.toLocalDate().atTime(Constants.CLINIC_OPEN_HOUR, 0), slot).toMinutes();
        return (int) (minutesFromOpen / Constants.SLOT_MINUTES);
    }

    /**
     * Says whether a moment falls inside the clinic's booking hours.
     *
     * @param slot the moment to check
     * @return true when the clinic books that time
     */
    public static boolean isWithinClinicHours(LocalDateTime slot) {
        LocalTime time = slot.toLocalTime();
        return !time.isBefore(LocalTime.of(Constants.CLINIC_OPEN_HOUR, 0))
                && time.isBefore(LocalTime.of(Constants.CLINIC_CLOSE_HOUR, 0));
    }

    /**
     * End of the slot that starts at the given moment.
     *
     * @param slot the start of the slot
     * @return the moment the slot ends
     */
    public static LocalDateTime endOf(LocalDateTime slot) {
        return slot.plusMinutes(Constants.SLOT_MINUTES);
    }

    /**
     * Says whether two moments fall on the same calendar day.
     *
     * @param a first moment
     * @param b second moment
     * @return true when both are on the same day
     */
    public static boolean sameDay(LocalDateTime a, LocalDateTime b) {
        return a != null && b != null && a.toLocalDate().equals(b.toLocalDate());
    }
}
