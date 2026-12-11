package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A patient of the clinic.
 *
 * <p>{@link #clone()} is a deep copy: the nested {@link Address} and both
 * collections are duplicated, so editing the clone never touches the original.</p>
 */
public class Patient extends Person implements Cloneable, Serializable {

    private static final long serialVersionUID = 1L;

    /** Postal address, a separate mutable object so cloning can be deep. */
    private Address address;
    /** Known allergies, without duplicates. */
    private final Set<String> allergies = new LinkedHashSet<>();
    /** Past conditions and procedures, in the order they were recorded. */
    private final List<String> medicalHistory = new ArrayList<>();

    /**
     * Creates a patient. Every person field is validated and the address must be present.
     *
     * @param id      the patient id
     * @param name    full name
     * @param age     age in years
     * @param gender  MALE, FEMALE or OTHER
     * @param phone   contact number
     * @param email   contact email
     * @param address postal address
     */
    public Patient(String id, String name, int age, String gender, String phone, String email,
                   Address address) {
        super(id, name, age, gender, phone, email);
        this.address = Validator.requireNonNull(address, "address");
    }

    private Patient(String id, LocalDateTime createdAt, String name, int age, String gender,
                    String phone, String email, Address address) {
        super(id, createdAt, name, age, gender, phone, email);
        this.address = address;
    }

    /**
     * Deep copy constructor: nested mutable state is recreated, not shared, which is
     * what makes {@link #clone()} a deep copy.
     *
     * @param other the patient to copy
     */
    public Patient(Patient other) {
        this(other.getId(), other.getCreatedAt(), other.getName(), other.getAge(), other.getGender(),
                other.getPhone(), other.getEmail(), new Address(other.address));
        this.allergies.addAll(other.allergies);
        this.medicalHistory.addAll(other.medicalHistory);
    }

    @Override
    public Patient clone() {
        return new Patient(this);
    }

    /** @return the postal address */
    public Address getAddress() {
        return address;
    }

    /** @param address the postal address, must not be null */
    public void setAddress(Address address) {
        this.address = Validator.requireNonNull(address, "address");
    }

    /**
     * Records an allergy, ignoring a duplicate.
     *
     * @param allergy the allergy to record
     */
    public void addAllergy(String allergy) {
        if (allergy == null || allergy.trim().isEmpty()) {
            throw new InvalidDataException("Allergy must not be empty", null, "allergy");
        }
        allergies.add(allergy.trim());
    }

    /**
     * Removes an allergy from the list.
     *
     * @param allergy the allergy to remove
     * @return true when it was recorded and is now gone
     */
    public boolean removeAllergy(String allergy) {
        return allergies.remove(allergy);
    }

    /** @return the recorded allergies, read only */
    public Set<String> getAllergies() {
        return Collections.unmodifiableSet(allergies);
    }

    /**
     * Adds one line of medical history.
     *
     * @param entry the text to add
     */
    public void addMedicalHistory(String entry) {
        if (entry == null || entry.trim().isEmpty()) {
            throw new InvalidDataException("Medical history entry must not be empty", null, "medicalHistory");
        }
        medicalHistory.add(entry.trim());
    }

    /** @return the medical history, read only */
    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    @Override
    public String getRole() {
        return "PATIENT";
    }

    @Override
    public String getSummary() {
        return String.format("%s (%s), %d yrs, %s, phone %s, allergies %s",
                getName(), getId(), getAge(), getGender(), getPhone(),
                allergies.isEmpty() ? "none" : allergies);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Patient patient = (Patient) o;
        return Objects.equals(address, patient.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), address);
    }
}
