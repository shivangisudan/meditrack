package com.airtribe.meditrack.service.notification;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject of the observer pattern.
 *
 * <p>Registration and publishing are synchronized so a reminder thread can
 * publish while the console registers a new observer.</p>
 */
public class AppointmentNotifier {

    private final List<AppointmentObserver> observers = new ArrayList<>();

    public synchronized void register(AppointmentObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public synchronized void unregister(AppointmentObserver observer) {
        observers.remove(observer);
    }

    public synchronized int observerCount() {
        return observers.size();
    }

    public synchronized void publish(AppointmentEvent event) {
        for (AppointmentObserver observer : new ArrayList<>(observers)) {
            observer.onAppointmentEvent(event);
        }
    }
}
