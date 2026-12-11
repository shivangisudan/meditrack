package com.airtribe.meditrack.service.notification;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import java.time.LocalDateTime;

/** What happened to an appointment, delivered to every registered observer. */
public final class AppointmentEvent {

    /** Kind of change that triggered the notification. */
    public enum Type {
        CREATED,
        CONFIRMED,
        CANCELLED,
        COMPLETED,
        REMINDER
    }

    private final Type type;
    private final Appointment appointment;
    private final AppointmentStatus status;
    private final LocalDateTime occurredAt;

    public AppointmentEvent(Type type, Appointment appointment) {
        this.type = type;
        this.appointment = appointment;
        this.status = appointment.getStatus();
        this.occurredAt = LocalDateTime.now();
    }

    public Type getType() {
        return type;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    @Override
    public String toString() {
        return type + " for " + appointment.getId() + " (" + status + ")";
    }
}
