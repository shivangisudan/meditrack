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

    public AppointmentService(PatientService patients, DoctorService doctors, AppointmentNotifier notifier) {
        this.patients = patients;
        this.doctors = doctors;
        this.notifier = notifier;
    }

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

    public Appointment add(Appointment appointment) {
        store.add(appointment);
        return appointment;
    }

    public Appointment getById(String id) {
        return store.find(id).orElseThrow(() -> new AppointmentNotFoundException(id));
    }

    public Appointment confirm(String id) {
        Appointment appointment = getById(id);
        appointment.changeStatus(AppointmentStatus.CONFIRMED);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.CONFIRMED, appointment));
        return appointment;
    }

    public Appointment cancel(String id) {
        Appointment appointment = getById(id);
        appointment.changeStatus(AppointmentStatus.CANCELLED);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.CANCELLED, appointment));
        return appointment;
    }

    public Appointment complete(String id) {
        Appointment appointment = getById(id);
        appointment.changeStatus(AppointmentStatus.COMPLETED);
        notifier.publish(new AppointmentEvent(AppointmentEvent.Type.COMPLETED, appointment));
        return appointment;
    }

    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    public List<Appointment> all() {
        return store.all();
    }

    public int count() {
        return store.size();
    }

    public DataStore<Appointment> store() {
        return store;
    }

    public List<Appointment> byDoctor(String doctorId) {
        return store.filter(a -> a.getDoctor().getId().equals(doctorId));
    }

    public List<Appointment> byPatient(String patientId) {
        return store.filter(a -> a.getPatient().getId().equals(patientId));
    }

    public List<Appointment> byDate(LocalDate date) {
        return store.filter(a -> a.getSlot().toLocalDate().equals(date));
    }

    public List<Appointment> active() {
        return store.filter(Appointment::isActive);
    }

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
