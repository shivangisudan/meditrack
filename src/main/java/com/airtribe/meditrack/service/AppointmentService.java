package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.SlotUnavailableException;
import com.airtribe.meditrack.service.notification.AppointmentEvent;
import com.airtribe.meditrack.service.notification.AppointmentNotifier;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.EntityType;
import com.airtribe.meditrack.util.IdGenerator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Booking, cancelling and listing appointments.
 *
 * <p>Every state change publishes an {@link AppointmentEvent}, which is how the
 * observer pattern keeps the console and the reminder scheduler in sync without
 * the service knowing about either of them.</p>
 */
public class AppointmentService {

    private final DataStore<Appointment> store = new DataStore<>();
    private final PatientService patients;
    private final DoctorService doctors;
    private final AppointmentNotifier notifier;

    /**
     * Wires the service to the clinic it works for.
     *
     * @param patients the patient registry, used to resolve a booking
     * @param doctors  the doctor registry, used to resolve a booking
     * @param notifier the subject that receives every appointment event
     */
    public AppointmentService(PatientService patients, DoctorService doctors, AppointmentNotifier notifier) {
        this.patients = patients;
        this.doctors = doctors;
        this.notifier = notifier;
    }

    /**
     * Books a visit after checking that the doctor is available, the slot is in the
     * future and the doctor is free at that time, then publishes a CREATED event.
     *
     * @param patientId the patient coming in
     * @param doctorId  the doctor seeing them
     * @param slot      start time of the visit
     * @param reason    why the patient is coming, may be empty
     * @return the new appointment, in PENDING status
     */
    public Appointment book(String patientId, String doctorId, LocalDateTime slot, String reason) {
        Patient patient = patients.getById(patientId);
        Doctor doctor = doctors.getById(doctorId);
        if (!doctor.isAvailable()) {
            throw new InvalidDataException("Dr. " + doctor.getName() + " is not available", null, "doctorId");
        }
        if (slot == null) {
            throw new InvalidDataException("Appointment slot must not be null", null, "slot");
        }
        if (!DateUtil.isFuture(slot)) {
            throw new InvalidDataException("Appointment slot must be in the future: " + DateUtil.format(slot),
                    null, "slot");
        }
        ensureSlotFree(doctor, slot);
        String id = IdGenerator.eager().nextId(EntityType.APPOINTMENT);
        Appointment appointment = new Appointment(id, patient, doctor, slot, reason);
        store.add(appointment);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.CREATED, appointment));
        return appointment;
    }

    /**
     * Stores an appointment that was built elsewhere, for example while loading a
     * saved session. No checks and no event, so loading never looks like a booking.
     *
     * @param appointment the appointment to store
     * @return the same appointment
     */
    public Appointment add(Appointment appointment) {
        store.add(appointment);
        return appointment;
    }

    /**
     * Looks an appointment up by id.
     *
     * @param id the appointment id
     * @return the appointment
     */
    public Appointment getById(String id) {
        return store.find(id).orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    /**
     * Confirms a pending appointment and publishes a CONFIRMED event.
     *
     * @param id the appointment id
     * @return the updated appointment
     */
    public Appointment confirm(String id) {
        Appointment appointment = getById(id);
        appointment.changeStatus(AppointmentStatus.CONFIRMED);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.CONFIRMED, appointment));
        return appointment;
    }

    /**
     * Cancels an appointment and publishes a CANCELLED event.
     *
     * @param id the appointment id
     * @return the updated appointment
     */
    public Appointment cancel(String id) {
        Appointment appointment = getById(id);
        appointment.changeStatus(AppointmentStatus.CANCELLED);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.CANCELLED, appointment));
        return appointment;
    }

    /**
     * Marks a confirmed appointment as completed and publishes a COMPLETED event.
     *
     * @param id the appointment id
     * @return the updated appointment
     */
    public Appointment complete(String id) {
        Appointment appointment = getById(id);
        appointment.changeStatus(AppointmentStatus.COMPLETED);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.COMPLETED, appointment));
        return appointment;
    }

    /**
     * Removes an appointment from the store.
     *
     * @param id the appointment id
     * @return true when an appointment was removed
     */
    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    /**
     * Every appointment in the clinic, in insertion order.
     *
     * @return a copy of the appointment list
     */
    public List<Appointment> all() {
        return store.all();
    }

    /**
     * How many appointments are stored.
     *
     * @return the appointment count
     */
    public int count() {
        return store.size();
    }

    /**
     * The underlying generic store, used by the persistence layer and the tests.
     *
     * @return the store holding the appointments
     */
    public DataStore<Appointment> store() {
        return store;
    }

    /**
     * Appointments of one doctor.
     *
     * @param doctorId the doctor id
     * @return the matching appointments
     */
    public List<Appointment> byDoctor(String doctorId) {
        return store.filter(a -> a.getDoctor().getId().equals(doctorId));
    }

    /**
     * Appointments of one patient.
     *
     * @param patientId the patient id
     * @return the matching appointments
     */
    public List<Appointment> byPatient(String patientId) {
        return store.filter(a -> a.getPatient().getId().equals(patientId));
    }

    /**
     * Appointments on one calendar day.
     *
     * @param date the day to look at
     * @return the matching appointments
     */
    public List<Appointment> byDate(LocalDate date) {
        return store.filter(a -> a.getSlot().toLocalDate().equals(date));
    }

    /**
     * Appointments that still hold their slot, pending or confirmed.
     *
     * @return the active appointments
     */
    public List<Appointment> active() {
        return store.filter(Appointment::isActive);
    }

    /**
     * Active appointments that start after now, earliest first.
     *
     * @return the upcoming appointments
     */
    public List<Appointment> upcoming() {
        LocalDateTime now = LocalDateTime.now();
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : store.all()) {
            if (appointment.isActive() && appointment.getSlot().isAfter(now)) {
                result.add(appointment);
            }
        }
        result.sort(Comparator.comparing(Appointment::getSlot));
        return result;
    }

    private void ensureSlotFree(Doctor doctor, LocalDateTime slot) {
        for (Appointment existing : store.all()) {
            if (!existing.isActive() || !existing.getDoctor().getId().equals(doctor.getId())) {
                continue;
            }
            boolean sameSlot = existing.getSlot().equals(slot);
            boolean overlaps = existing.getSlot().isBefore(slot.plusMinutes(30))
                    && existing.getEndTime().isAfter(slot);
            if (sameSlot || overlaps) {
                throw new SlotUnavailableException(slot, "already booked by appointment " + existing.getId());
            }
        }
    }
}
