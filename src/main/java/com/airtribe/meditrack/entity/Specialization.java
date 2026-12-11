package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;

/**
 * Medical specialisation of a {@link Doctor}. Replaces free-text strings so a
 * doctor's department can never be a typo.
 */
public enum Specialization {

    /** General medicine, the default when nothing else matches. */
    GENERAL_MEDICINE("General Medicine", 500.0),
    /** Heart and circulation. */
    CARDIOLOGY("Cardiology", 1500.0),
    /** Skin, hair and nails. */
    DERMATOLOGY("Dermatology", 900.0),
    /** Bones, joints and muscles. */
    ORTHOPAEDICS("Orthopaedics", 1200.0),
    /** Children. */
    PAEDIATRICS("Paediatrics", 800.0),
    /** Brain and nerves. */
    NEUROLOGY("Neurology", 1600.0),
    /** Ear, nose and throat. */
    ENT("ENT", 700.0);

    private final String label;
    private final double defaultFee;

    Specialization(String label, double defaultFee) {
        this.label = label;
        this.defaultFee = defaultFee;
    }

    /** @return the label shown in the console */
    public String getLabel() {
        return label;
    }

    /** @return the fee used when a doctor is registered with this specialisation */
    public double getDefaultFee() {
        return defaultFee;
    }

    /**
     * Parses a specialisation from user input or a CSV column.
     *
     * @throws InvalidDataException when the value does not match any constant
     */
    /**
     * Reads a specialisation from what the user typed, accepting the constant name or the label.
     *
     * @param raw e.g. {@code CARDIOLOGY} or {@code Cardiology}
     * @return the matching specialisation
     */
    public static Specialization fromString(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new InvalidDataException("Specialization must not be empty", null, "specialization");
        }
        String normalised = raw.trim().toUpperCase().replace(' ', '_');
        for (Specialization specialization : values()) {
            if (specialization.name().equals(normalised) || specialization.label.equalsIgnoreCase(raw.trim())) {
                return specialization;
            }
        }
        throw new InvalidDataException("Unknown specialization: " + raw, null, "specialization");
    }
}
