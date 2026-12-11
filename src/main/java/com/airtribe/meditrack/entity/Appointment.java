package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Billable;
import com.airtribe.meditrack.service.billing.BillingStrategy;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.Validator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A booked visit: which patient, which doctor, when, and in which state.
 *
 * <p>{@link #clone()} is a deep copy - the patient and the doctor are cloned too,
 * so editing the copy of the appointment cannot change the original patient's
 * address or history.</p>
 */
public class Appointment extends MedicalEntity implements Cloneable, Billable, Serializable {

    private static final long serialVersionUID = 1L;

    private Patient patient;
    private Doctor doctor;
    private LocalDateTime slot;
    private AppointmentStatus status;
    private String reason;
    private final List<String> notes = new ArrayList<>();

    public Appointment(String id, Patient patient, Doctor doctor, LocalDateTime slot, String reason) {
        super(id);
        this.patient = Validator.requireNonNull(patient, "patient");
        this.doctor = Validator.requireNonNull(doctor, "doctor");
        setSlot(slot);
        this.reason = reason == null ? "" : reason.trim();
        this.status = AppointmentStatus.PENDING;
    }

    private Appointment(String id, LocalDateTime createdAt, Patient patient, Doctor doctor,
                        LocalDateTime slot, AppointmentStatus status, String reason, List<String> notes) {
        super(id, createdAt);
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
        this.status = status;
        this.reason = reason;
        this.notes.addAll(notes);
    }

    /** Deep copy: nested patient and doctor are cloned, the notes list is copied. */
    public Appointment(Appointment other) {
        this(other.getId(), other.getCreatedAt(), other.patient.clone(), other.doctor.clone(),
                other.slot, other.status, other.reason, other.notes);
    }

    @Override
    public Appointment clone() {
        return new Appointment(this);
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getSlot() {
        return slot;
    }

    public final void setSlot(LocalDateTime slot) {
        if (slot == null) {
            throw new InvalidDataException("Appointment slot must not be null", null, "slot");
        }
        if (!DateUtil.isWithinClinicHours(slot)) {
            throw new InvalidDataException(
                    "Appointments are only booked between " + Constants.CLINIC_OPEN_HOUR + ":00 and "
                            + Constants.CLINIC_CLOSE_HOUR + ":00, got " + DateUtil.format(slot), null, "slot");
        }
        this.slot = slot;
    }

    public LocalDateTime getEndTime() {
        return slot.plusMinutes(Constants.SLOT_MINUTES);
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    /** Moves the appointment to {@code next}, rejecting impossible transitions. */
    public void changeStatus(AppointmentStatus next) {
        if (next == null) {
            throw new InvalidDataException("Target status must not be null", null, "status");
        }
        if (!status.canTransitionTo(next)) {
            throw new InvalidDataException(
                    "Cannot move appointment " + getId() + " from " + status + " to " + next, null, "status");
        }
        this.status = next;
    }

    public boolean isActive() {
        return status == AppointmentStatus.PENDING || status == AppointmentStatus.CONFIRMED;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason == null ? "" : reason.trim();
    }

    public void addNote(String note) {
        notes.add(Validator.requireText(note, "note"));
    }

    public List<String> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    @Override
    public Bill generateBill(BillingStrategy strategy) {
        return Validator.requireNonNull(strategy, "billingStrategy").generateBill(this);
    }

    @Override
    public String getSummary() {
        return String.format("Appointment %s - %s with Dr. %s on %s [%s]",
                getId(), patient.getName(), doctor.getName(), DateUtil.format(slot), status);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Appointment that = (Appointment) o;
        return slot.equals(that.slot) && status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), slot, status);
    }
}
