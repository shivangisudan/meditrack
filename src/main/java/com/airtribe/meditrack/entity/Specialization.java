package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;

/**
 * Medical specialisation of a {@link Doctor}. Replaces free-text strings so a
 * doctor's department can never be a typo.
 */
public enum Specialization {

    GENERAL_MEDICINE("General Medicine", 500.0),
    CARDIOLOGY("Cardiology", 1500.0),
    DERMATOLOGY("Dermatology", 900.0),
    ORTHOPAEDICS("Orthopaedics", 1200.0),
    PAEDIATRICS("Paediatrics", 800.0),
    NEUROLOGY("Neurology", 1600.0),
    ENT("ENT", 700.0);

    private final String label;
    private final double defaultFee;

    Specialization(String label, double defaultFee) {
        this.label = label;
        this.defaultFee = defaultFee;
    }

    public String getLabel() {
        return label;
    }

    public double getDefaultFee() {
        return defaultFee;
    }

    /**
     * Parses a specialisation from user input or a CSV column.
     *
     * @throws InvalidDataException when the value does not match any constant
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
