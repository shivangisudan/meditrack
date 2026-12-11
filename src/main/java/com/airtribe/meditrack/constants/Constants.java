package com.airtribe.meditrack.constants;

import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Application-wide configuration.
 *
 * <p>The values that depend on the environment are placed into an unmodifiable
 * map from a static block, so they are resolved once, when the class is first
 * loaded, and cannot be changed afterwards.</p>
 */
public final class Constants {

    public static final String APP_NAME = "MediTrack";
    public static final String APP_VERSION = "1.0.0";

    public static final double DEFAULT_TAX_RATE = 0.18;
    public static final double SENIOR_CITIZEN_AGE = 60;
    public static final double SENIOR_CITIZEN_DISCOUNT_RATE = 0.10;
    public static final double INSURANCE_COVERAGE_RATE = 0.70;
    public static final int SLOT_MINUTES = 30;
    public static final int CLINIC_OPEN_HOUR = 9;
    public static final int CLINIC_CLOSE_HOUR = 18;

    public static final String DATA_DIR = "data";
    public static final String PATIENTS_CSV = DATA_DIR + "/patients.csv";
    public static final String DOCTORS_CSV = DATA_DIR + "/doctors.csv";
    public static final String APPOINTMENTS_CSV = DATA_DIR + "/appointments.csv";
    public static final String CLINIC_SNAPSHOT = DATA_DIR + "/clinic.ser";

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    public static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    /** Runtime settings, built once by the static initialiser below. */
    private static final Map<String, String> RUNTIME_SETTINGS;

    static {
        Map<String, String> settings = new LinkedHashMap<>();
        settings.put("clinic.name", "MediTrack Clinic");
        settings.put("clinic.city", "Gurugram");
        settings.put("billing.currency", "INR");
        settings.put("reminder.minutesBefore", "30");
        RUNTIME_SETTINGS = Collections.unmodifiableMap(settings);
    }

    private Constants() {
        // utility class
    }

    public static Map<String, String> runtimeSettings() {
        return RUNTIME_SETTINGS;
    }
}
