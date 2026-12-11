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

    private Address address;
    private final Set<String> allergies = new LinkedHashSet<>();
    private final List<String> medicalHistory = new ArrayList<>();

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

    /** Deep copy constructor: nested mutable state is recreated, not shared. */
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

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = Validator.requireNonNull(address, "address");
    }

    public void addAllergy(String allergy) {
        if (allergy == null || allergy.trim().isEmpty()) {
            throw new InvalidDataException("Allergy must not be empty", null, "allergy");
        }
        allergies.add(allergy.trim());
    }

    public boolean removeAllergy(String allergy) {
        return allergies.remove(allergy);
    }

    public Set<String> getAllergies() {
        return Collections.unmodifiableSet(allergies);
    }

    public void addMedicalHistory(String entry) {
        if (entry == null || entry.trim().isEmpty()) {
            throw new InvalidDataException("Medical history entry must not be empty", null, "medicalHistory");
        }
        medicalHistory.add(entry.trim());
    }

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
