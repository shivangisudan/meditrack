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

    /**
     * Registers a doctor, generating the id and validating every field.
     *
     * @param name           full name
     * @param age            age in years
     * @param gender         MALE, FEMALE or OTHER
     * @param phone          contact number
     * @param email          contact email
     * @param specialization the department
     * @param fee            consultation fee
     * @param yearsOfExperience years of experience
     * @return the stored doctor
     */
    public Doctor register(String name, int age, String gender, String phone, String email,
                           Specialization specialization, double fee, int yearsOfExperience) {
        String id = IdGenerator.eager().nextId(EntityType.DOCTOR);
        Doctor doctor = new Doctor(id, name, age, gender, phone, email, specialization, fee, yearsOfExperience);
        store.add(doctor);
        return doctor;
    }

    /**
     * Stores a doctor that was built elsewhere, for example while loading a saved session.
     *
     * @param doctor the doctor to store
     * @return the same doctor
     */
    public Doctor add(Doctor doctor) {
        store.add(doctor);
        return doctor;
    }

    /**
     * Looks a doctor up by id.
     *
     * @param id the doctor id
     * @return the doctor
     */
    public Doctor getById(String id) {
        return store.find(id).orElseThrow(() -> new DoctorNotFoundException(id));
    }

    /**
     * Changes what a doctor charges for a consultation.
     *
     * @param id  the doctor id
     * @param fee the new fee
     * @return the updated doctor
     */
    public Doctor updateFee(String id, double fee) {
        Doctor doctor = getById(id);
        doctor.setConsultationFee(fee);
        return doctor;
    }

    /**
     * Marks a doctor as taking appointments or not.
     *
     * @param id        the doctor id
     * @param available true when the doctor can be booked
     * @return the updated doctor
     */
    public Doctor setAvailability(String id, boolean available) {
        Doctor doctor = getById(id);
        doctor.setAvailable(available);
        return doctor;
    }

    /**
     * Removes a doctor from the registry.
     *
     * @param id the doctor id
     * @return true when a doctor was removed
     */
    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    /**
     * Every registered doctor, in insertion order.
     *
     * @return a copy of the doctor list
     */
    public List<Doctor> all() {
        return store.all();
    }

    /** @return how many doctors are registered */
    public int count() {
        return store.size();
    }

    /** @return the store holding the doctors, used by persistence and the tests */
    public DataStore<Doctor> store() {
        return store;
    }

    /** Overload 1: id lookup. */
    /**
     * Finds a doctor by exact id.
     *
     * @param id the doctor id
     * @return the matching doctor
     */
    public Doctor searchDoctor(String id) {
        return getById(id);
    }

    /** Overload 2: name search, exact or partial. */
    /**
     * Finds doctors by name, either an exact match or a contains match.
     *
     * @param name    the name to look for
     * @param partial true for a contains match, false for an exact match
     * @return the matching doctors
     */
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
    /**
     * Finds every doctor in one specialisation.
     *
     * @param specialization the department to look for
     * @return the matching doctors
     */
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

    /**
     * Doctors who are currently taking appointments.
     *
     * @return the available doctors
     */
    public List<Doctor> availableDoctors() {
        return store.filter(Doctor::isAvailable);
    }

    /**
     * Doctors sorted by consultation fee, cheapest first.
     *
     * @return the doctors, sorted by fee
     */
    public List<Doctor> sortedByFee() {
        List<Doctor> doctors = store.all();
        doctors.sort(Comparator.comparingDouble(Doctor::getConsultationFee).thenComparing(Doctor::getName));
        return doctors;
    }
}
