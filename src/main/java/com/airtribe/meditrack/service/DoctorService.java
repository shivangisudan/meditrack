package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.DoctorNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.EntityType;
import com.airtribe.meditrack.util.IdGenerator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/** Doctor CRUD and search. */
public class DoctorService implements Searchable<Doctor> {

    private final DataStore<Doctor> store = new DataStore<>();

    public Doctor register(String name, int age, String gender, String phone, String email,
                           Specialization specialization, double fee, int yearsOfExperience) {
        String id = IdGenerator.eager().nextId(EntityType.DOCTOR);
        Doctor doctor = new Doctor(id, name, age, gender, phone, email, specialization, fee, yearsOfExperience);
        store.add(doctor);
        return doctor;
    }

    public Doctor add(Doctor doctor) {
        store.add(doctor);
        return doctor;
    }

    public Doctor getById(String id) {
        return store.find(id).orElseThrow(() -> new DoctorNotFoundException(id));
    }

    public Doctor updateFee(String id, double fee) {
        Doctor doctor = getById(id);
        doctor.setConsultationFee(fee);
        return doctor;
    }

    public Doctor setAvailability(String id, boolean available) {
        Doctor doctor = getById(id);
        doctor.setAvailable(available);
        return doctor;
    }

    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    public List<Doctor> all() {
        return store.all();
    }

    public int count() {
        return store.size();
    }

    public DataStore<Doctor> store() {
        return store;
    }

    /** Overload 1: id lookup. */
    public Doctor searchDoctor(String id) {
        return getById(id);
    }

    /** Overload 2: name search, exact or partial. */
    public List<Doctor> searchDoctor(String name, boolean partial) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Search name must not be empty", null, "name");
        }
        String needle = name.trim().toLowerCase(Locale.ROOT);
        List<Doctor> matches = new ArrayList<>();
        for (Doctor doctor : store.all()) {
            String candidate = doctor.getName().toLowerCase(Locale.ROOT);
            if (partial ? candidate.contains(needle) : candidate.equals(needle)) {
                matches.add(doctor);
            }
        }
        return matches;
    }

    /** Overload 3: everyone in one specialisation. */
    public List<Doctor> searchDoctor(Specialization specialization) {
        List<Doctor> matches = new ArrayList<>();
        for (Doctor doctor : store.all()) {
            if (doctor.getSpecialization() == specialization) {
                matches.add(doctor);
            }
        }
        return matches;
    }

    @Override
    public List<Doctor> search(Predicate<Doctor> criteria) {
        return store.filter(criteria);
    }

    public List<Doctor> availableDoctors() {
        return store.filter(Doctor::isAvailable);
    }

    public List<Doctor> sortedByFee() {
        List<Doctor> doctors = store.all();
        doctors.sort(Comparator.comparingDouble(Doctor::getConsultationFee).thenComparing(Doctor::getName));
        return doctors;
    }
}
