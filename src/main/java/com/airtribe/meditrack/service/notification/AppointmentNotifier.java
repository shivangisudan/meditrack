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

    /**
     * Adds an observer. Registering the same observer twice has no effect.
     *
     * @param observer the listener to add
     */
    public synchronized void register(AppointmentObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer, for example when its window closes.
     *
     * @param observer the listener to remove
     */
    public synchronized void unregister(AppointmentObserver observer) {
        observers.remove(observer);
    }

    /**
     * Number of listeners currently registered, used by the tests.
     *
     * @return how many observers are registered
     */
    public synchronized int observerCount() {
        return observers.size();
    }

    /**
     * Delivers one event to every observer. The list is copied first so an observer
     * may register or unregister while being notified.
     *
     * @param event the change to deliver
     */
    public synchronized void publish(AppointmentEvent event) {
        for (AppointmentObserver observer : new ArrayList<>(observers)) {
            observer.onAppointmentEvent(event);
        }
    }
}
