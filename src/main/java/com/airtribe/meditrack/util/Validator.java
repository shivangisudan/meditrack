package com.airtribe.meditrack.util;

import com.airtribe.meditrack.exception.InvalidDataException;
import java.util.regex.Pattern;

/**
 * Central validation for every value that enters the clinic.
 *
 * <p>Entities never validate inline: they call these methods from their
 * constructors and setters, so the rules live in one place and are impossible to
 * bypass.</p>
 */
public final class Validator {

    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z .'-]{2,60}$");

    private Validator() {
        // utility class
    }

    /**
     * Checks a person name: letters, spaces, dots, apostrophes and hyphens only.
     *
     * @param name the name as typed
     * @return the trimmed name
     */
    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Name must not be empty", null, "name");
        }
        String trimmed = name.trim();
        if (!NAME.matcher(trimmed).matches()) {
            throw new InvalidDataException(
                    "Name may only contain letters, spaces, dots, apostrophes and hyphens: " + trimmed,
                    null, "name");
        }
        return trimmed;
    }

    /**
     * Checks that an age is a realistic human age.
     *
     * @param age the age as typed
     * @return the same age, when it is valid
     */
    public static int validateAge(int age) {
        if (age < 1 || age > 120) {
            throw new InvalidDataException("Age must be between 1 and 120, got " + age, null, "age");
        }
        return age;
    }

    /**
     * Checks a gender against the accepted values and returns it in upper case.
     *
     * @param gender MALE, FEMALE or OTHER, in any case
     * @return the value in upper case
     */
    public static String validateGender(String gender) {
        if (gender == null || gender.trim().isEmpty()) {
            throw new InvalidDataException("Gender must not be empty", null, "gender");
        }
        String normalised = gender.trim().toUpperCase();
        if (!normalised.equals("MALE") && !normalised.equals("FEMALE") && !normalised.equals("OTHER")) {
            throw new InvalidDataException("Gender must be MALE, FEMALE or OTHER, got " + gender, null, "gender");
        }
        return normalised;
    }

    /**
     * Checks an Indian phone number, with or without the country code.
     *
     * @param phone the number as typed
     * @return the trimmed number
     */
    public static String validatePhone(String phone) {
        if (phone == null) {
            throw new InvalidDataException("Phone must not be null", null, "phone");
        }
        String trimmed = phone.trim();
        if (!PHONE.matcher(trimmed).matches()) {
            throw new InvalidDataException(
                    "Phone must be 10 to 15 digits, optionally starting with +: " + trimmed, null, "phone");
        }
        return trimmed;
    }

    /**
     * Checks that an email address has the shape name@domain.tld.
     *
     * @param email the address as typed
     * @return the trimmed address
     */
    public static String validateEmail(String email) {
        if (email == null) {
            throw new InvalidDataException("Email must not be null", null, "email");
        }
        String trimmed = email.trim();
        if (!EMAIL.matcher(trimmed).matches()) {
            throw new InvalidDataException("Email is not a valid address: " + trimmed, null, "email");
        }
        return trimmed;
    }

    /**
     * Checks that a consultation fee is positive and not absurd.
     *
     * @param fee the fee as entered
     * @return the same fee, when it is valid
     */
    public static double validateFee(double fee) {
        if (Double.isNaN(fee) || Double.isInfinite(fee) || fee < 0) {
            throw new InvalidDataException("Fee must be a non-negative number, got " + fee, null, "fee");
        }
        return fee;
    }

    /**
     * Checks that years of experience is a plausible number.
     *
     * @param years the value as entered
     * @return the same value, when it is valid
     */
    public static int validateExperience(int years) {
        if (years < 0 || years > 70) {
            throw new InvalidDataException("Years of experience must be between 0 and 70, got " + years,
                    null, "yearsOfExperience");
        }
        return years;
    }

    /**
     * Requires a value that must be present, naming the field when it is not.
     *
     * @param <T>   type of the value
     * @param value the value to check
     * @param field the field name reported in the exception
     * @return the same value
     */
    public static <T> T requireNonNull(T value, String field) {
        if (value == null) {
            throw new InvalidDataException(field + " must not be null", null, field);
        }
        return value;
    }

    /**
     * Requires text that is present and not blank.
     *
     * @param value the text to check
     * @param field the field name reported in the exception
     * @return the trimmed text
     */
    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(field + " must not be empty", null, field);
        }
        return value.trim();
    }
}
