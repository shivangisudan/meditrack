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

    /** Name shown in the banner and in the usage text. */
    public static final String APP_NAME = "MediTrack";
    /** Version string reported by the usage text. */
    public static final String APP_VERSION = "1.0.0";

    /** Tax added to every bill, 18 percent. */
    public static final double DEFAULT_TAX_RATE = 0.18;
    /** Age from which the senior citizen concession applies. */
    public static final double SENIOR_CITIZEN_AGE = 60;
    /** Concession given to senior citizens, 10 percent. */
    public static final double SENIOR_CITIZEN_DISCOUNT_RATE = 0.10;
    /** Share of a bill the insurance strategy covers by default. */
    public static final double INSURANCE_COVERAGE_RATE = 0.70;
    /** Length of one appointment slot, in minutes. */
    public static final int SLOT_MINUTES = 30;
    /** First hour the clinic books appointments, on a 24 hour clock. */
    public static final int CLINIC_OPEN_HOUR = 9;
    /** Hour the clinic stops booking appointments, on a 24 hour clock. */
    public static final int CLINIC_CLOSE_HOUR = 18;

    /** Default folder for the saved files, relative to the working directory. */
    public static final String DATA_DIR = "data";
    /** CSV file holding the patients. */
    public static final String PATIENTS_CSV = DATA_DIR + "/patients.csv";
    /** CSV file holding the doctors. */
    public static final String DOCTORS_CSV = DATA_DIR + "/doctors.csv";
    /** CSV file holding the appointments. */
    public static final String APPOINTMENTS_CSV = DATA_DIR + "/appointments.csv";
    /** Java serialization snapshot of the whole clinic. */
    public static final String CLINIC_SNAPSHOT = DATA_DIR + "/clinic.ser";

    /** Date format used in the console and in the CSV files. */
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    /** Date and time format used in the console and in the CSV files. */
    public static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    /** ISO style format used in the serialization round trip. */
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

    /**
     * The settings built by the static block, read only.
     *
     * @return clinic name, city, currency and reminder lead time
     */
    public static Map<String, String> runtimeSettings() {
        return RUNTIME_SETTINGS;
    }
}
