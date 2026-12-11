package com.airtribe.meditrack.service.notification;

import com.airtribe.meditrack.entity.Appointment;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Schedules appointment reminders on a background {@link Timer} thread.
 *
 * <p>Each reminder is a {@link TimerTask}, which is the concurrency part of the
 * brief: work happens off the main thread, the list of fired reminders is a
 * synchronized collection, and the timer is a daemon so the JVM can still exit.</p>
 */
public class ReminderScheduler {

    private final Timer timer = new Timer("meditrack-reminder", true);
    private final AppointmentNotifier notifier;
    private final List<String> firedReminders = Collections.synchronizedList(new ArrayList<>());

    public ReminderScheduler(AppointmentNotifier notifier) {
        this.notifier = notifier;
    }

    public void scheduleReminder(Appointment appointment, long delayMillis) {
        timer.schedule(new ReminderTask(appointment), delayMillis);
    }

    /** Reminders that have already fired, newest last. */
    public List<String> getFiredReminders() {
        synchronized (firedReminders) {
            return new ArrayList<>(firedReminders);
        }
    }

    public void shutdown() {
        timer.cancel();
    }

    private final class ReminderTask extends TimerTask {

        private final Appointment appointment;

        private ReminderTask(Appointment appointment) {
            this.appointment = appointment;
        }

        @Override
        public void run() {
            firedReminders.add("Reminder for " + appointment.getId() + " at " + appointment.getSlot());
            notifier.publish(new AppointmentEvent(AppointmentEvent.Type.REMINDER, appointment));
        }
    }
}
