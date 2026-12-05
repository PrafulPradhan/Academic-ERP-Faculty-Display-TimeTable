package com.iiitb.erp.service;

import com.iiitb.erp.exception.BadRequestException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility methods for validating, normalizing, sorting, and clash-checking timetable slots.
 */
public final class TimeSlotUtils {

    private static final Pattern SLOT_PATTERN =
            Pattern.compile("^([01]?\\d|2[0-3]):([0-5]\\d)\\s*-\\s*([01]?\\d|2[0-3]):([0-5]\\d)$");
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private static final Map<String, Integer> DAY_ORDER = Map.of(
            "MONDAY", 1,
            "TUESDAY", 2,
            "WEDNESDAY", 3,
            "THURSDAY", 4,
            "FRIDAY", 5,
            "SATURDAY", 6
    );

    public static final List<String> VALID_DAYS = List.of(
            "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"
    );

    private TimeSlotUtils() {
    }

    public record TimeRange(LocalTime start, LocalTime end, String normalizedLabel) {
        public boolean overlaps(TimeRange other) {
            return this.start.isBefore(other.end) && other.start.isBefore(this.end);
        }
    }

    public static String normalizeDay(String rawDay) {
        if (rawDay == null || rawDay.isBlank()) {
            throw new BadRequestException("INVALID_DAY", "Day of week is required.");
        }
        String normalized = rawDay.trim().toUpperCase();
        if (!DAY_ORDER.containsKey(normalized)) {
            throw new BadRequestException("INVALID_DAY",
                    "Invalid day '" + rawDay + "'. Allowed values: MONDAY through SATURDAY.");
        }
        return normalized;
    }

    public static int daySortOrder(String day) {
        if (day == null) {
            return 99;
        }
        return DAY_ORDER.getOrDefault(day.trim().toUpperCase(), 99);
    }

    public static TimeRange parseAndValidate(String rawTime) {
        if (rawTime == null || rawTime.isBlank()) {
            throw new BadRequestException("INVALID_TIME_SLOT", "Time slot is required (format HH:mm - HH:mm).");
        }
        Matcher matcher = SLOT_PATTERN.matcher(rawTime.trim());
        if (!matcher.matches()) {
            throw new BadRequestException("INVALID_TIME_SLOT",
                    "Invalid time slot '" + rawTime + "'. Expected 24-hour format HH:mm - HH:mm (e.g. 09:30 - 11:00).");
        }
        try {
            LocalTime start = LocalTime.of(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
            LocalTime end = LocalTime.of(Integer.parseInt(matcher.group(3)), Integer.parseInt(matcher.group(4)));
            if (!start.isBefore(end)) {
                throw new BadRequestException("INVALID_TIME_RANGE",
                        "Start time (" + start + ") must be strictly before end time (" + end + ").");
            }
            String formatted = start.format(HH_MM) + " - " + end.format(HH_MM);
            return new TimeRange(start, end, formatted);
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            throw new BadRequestException("INVALID_TIME_SLOT", "Unable to parse time slot: " + rawTime);
        }
    }

    public static LocalTime extractStartTimeOrMidnight(String rawTime) {
        try {
            return parseAndValidate(rawTime).start();
        } catch (RuntimeException ex) {
            return LocalTime.MIDNIGHT;
        }
    }
}
