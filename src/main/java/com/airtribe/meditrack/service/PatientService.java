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

    public Patient register(String name, int age, String gender, String phone, String email, Address address) {
        String id = IdGenerator.eager().nextId(EntityType.PATIENT);
        Patient patient = new Patient(id, name, age, gender, phone, email, address);
        store.add(patient);
        return patient;
    }

    public Patient add(Patient patient) {
        store.add(patient);
        return patient;
    }

    public Patient getById(String id) {
        return store.find(id).orElseThrow(() -> new PatientNotFoundException(id));
    }

    public Patient update(String id, String phone, String email, Address address) {
        Patient patient = getById(id);
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);
        return patient;
    }

    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    public List<Patient> all() {
        return store.all();
    }

    public int count() {
        return store.size();
    }

    public DataStore<Patient> store() {
        return store;
    }

    /** Overload 1: exact id lookup. */
    public Patient searchPatient(String id) {
        return getById(id);
    }

    /** Overload 2: name search, exact or partial. */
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

    public List<Patient> sortedByName() {
        List<Patient> patients = store.all();
        patients.sort(Comparator.comparing(Patient::getName));
        return patients;
    }
}
