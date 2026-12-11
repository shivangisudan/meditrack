package com.airtribe.meditrack.service.notification;

/** Observer pattern: a listener that reacts to appointment changes. */
public interface AppointmentObserver {

    void onAppointmentEvent(AppointmentEvent event);
}
