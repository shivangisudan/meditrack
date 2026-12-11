package com.airtribe.meditrack.service.notification;

/** Observer pattern: a listener that reacts to appointment changes. */
public interface AppointmentObserver {

    /**
     * Called once for every appointment change published by the notifier.
     *
     * @param event what changed and when
     */
    void onAppointmentEvent(AppointmentEvent event);
}
