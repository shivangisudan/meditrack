package com.airtribe.meditrack.service.notification;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import java.time.LocalDateTime;

/** What happened to an appointment, delivered to every registered observer. */
public final class AppointmentEvent {

    /** Kind of change that triggered the notification. */
    public enum Type {
        /** A new appointment was booked. */
        CREATED,
        /** The clinic confirmed the appointment. */
        CONFIRMED,
        /** The appointment was cancelled. */
        CANCELLED,
        /** The visit was completed. */
        COMPLETED,
        /** The reminder timer fired before the visit. */
        REMINDER
    }

    private final Type type;
    private final Appointment appointment;
    private final AppointmentStatus status;
    private final LocalDateTime occurredAt;

    /**
     * Captures one change to an appointment, stamped with the current time.
     *
     * @param type        the kind of change
     * @param appointment the appointment as it is after the change
     */
    public AppointmentEvent(Type type, Appointment appointment) {
        this.type = type;
        this.appointment = appointment;
        this.status = appointment.getStatus();
        this.occurredAt = LocalDateTime.now();
    }

    /** @return the kind of change */
    public Type getType() {
        return type;
    }

    /** @return the appointment as it was when the event was created */
    public Appointment getAppointment() {
        return appointment;
    }

    /** @return the appointment status at the time of the change */
    public AppointmentStatus getStatus() {
        return status;
    }

    /** @return when the change happened */
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    @Override
    public String toString() {
        return type + " for " + appointment.getId() + " (" + status + ")";
    }
}
