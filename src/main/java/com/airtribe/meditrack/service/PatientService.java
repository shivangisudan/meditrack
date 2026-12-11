package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Address;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.PatientNotFoundException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.EntityType;
import com.airtribe.meditrack.util.IdGenerator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * Patient CRUD and search.
 *
 * <p>The three {@code searchPatient} methods are overloads: the same name with
 * different parameter lists, resolved at compile time by the argument types.</p>
 */
public class PatientService implements Searchable<Patient> {

    private final DataStore<Patient> store = new DataStore<>();

    /**
     * Registers a patient, generating the id and validating every field.
     *
     * @param name    full name
     * @param age     age in years
     * @param gender  MALE, FEMALE or OTHER
     * @param phone   contact number
     * @param email   contact email
     * @param address postal address
     * @return the stored patient
     */
    public Patient register(String name, int age, String gender, String phone, String email, Address address) {
        String id = IdGenerator.eager().nextId(EntityType.PATIENT);
        Patient patient = new Patient(id, name, age, gender, phone, email, address);
        store.add(patient);
        return patient;
    }

    /**
     * Stores a patient that was built elsewhere, for example while loading a saved session.
     *
     * @param patient the patient to store
     * @return the same patient
     */
    public Patient add(Patient patient) {
        store.add(patient);
        return patient;
    }

    /**
     * Looks a patient up by id.
     *
     * @param id the patient id
     * @return the patient
     */
    public Patient getById(String id) {
        return store.find(id).orElseThrow(() -> new PatientNotFoundException(id));
    }

    /**
     * Updates the contact details of a patient.
     *
     * @param id      the patient id
     * @param phone   new contact number
     * @param email   new contact email
     * @param address new postal address
     * @return the updated patient
     */
    public Patient update(String id, String phone, String email, Address address) {
        Patient patient = getById(id);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);
        return patient;
    }

    /**
     * Removes a patient from the registry.
     *
     * @param id the patient id
     * @return true when a patient was removed
     */
    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    /**
     * Every registered patient, in insertion order.
     *
     * @return a copy of the patient list
     */
    public List<Patient> all() {
        return store.all();
    }

    /** @return how many patients are registered */
    public int count() {
        return store.size();
    }

    /** @return the store holding the patients, used by persistence and the tests */
    public DataStore<Patient> store() {
        return store;
    }

    /** Overload 1: exact id lookup. */
    /**
     * Finds a patient by exact id.
     *
     * @param id the patient id
     * @return the matching patient
     */
    public Patient searchPatient(String id) {
        return getById(id);
    }

    /** Overload 2: name search, exact or partial. */
    /**
     * Finds patients by name, either an exact match or a contains match.
     *
     * @param name    the name to look for
     * @param partial true for a contains match, false for an exact match
     * @return the matching patients
     */
    public List<Patient> searchPatient(String name, boolean partial) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Search name must not be empty", null, "name");
        }
        String needle = name.trim().toLowerCase(Locale.ROOT);
        List<Patient> matches = new ArrayList<>();
        for (Patient patient : store.all()) {
            String candidate = patient.getName().toLowerCase(Locale.ROOT);
            if (partial ? candidate.contains(needle) : candidate.equals(needle)) {
                matches.add(patient);
            }
        }
        return matches;
    }

    /** Overload 3: patients of an exact age. */
    /**
     * Finds every patient of one age.
     *
     * @param age the age to look for
     * @return the matching patients
     */
    public List<Patient> searchPatient(int age) {
        List<Patient> matches = new ArrayList<>();
        for (Patient patient : store.all()) {
            if (patient.getAge() == age) {
                matches.add(patient);
            }
        }
        return matches;
    }

    @Override
    public List<Patient> search(Predicate<Patient> criteria) {
        return store.filter(criteria);
    }

    /**
     * Patients sorted by name, for the console list.
     *
     * @return the patients, sorted by name
     */
    public List<Patient> sortedByName() {
        List<Patient> patients = store.all();
        patients.sort(Comparator.comparing(Patient::getName));
        return patients;
    }
}
