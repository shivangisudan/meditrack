package com.airtribe.meditrack.service.notification;

import com.airtribe.meditrack.util.DateUtil;

/** Prints appointment notifications to the console, the default observer. */
public class ConsoleAppointmentObserver implements AppointmentObserver {

    @Override
    public void onAppointmentEvent(AppointmentEvent event) {
        String message = String.format("[%s] %s %s with Dr. %s on %s",
                event.getType(),
                event.getAppointment().getPatient().getName(),
                event.getAppointment().getId(),
                event.getAppointment().getDoctor().getName(),
                DateUtil.format(event.getAppointment().getSlot()));
        System.out.println("  * notification: " + message);
    }
}
