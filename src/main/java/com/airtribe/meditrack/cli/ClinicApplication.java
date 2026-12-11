package com.airtribe.meditrack.cli;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Address;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.service.AnalyticsService;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.service.PersistenceService;
import com.airtribe.meditrack.service.notification.AppointmentNotifier;
import com.airtribe.meditrack.service.notification.ConsoleAppointmentObserver;
import com.airtribe.meditrack.service.notification.ReminderScheduler;
import com.airtribe.meditrack.util.AIHelper;
import java.time.LocalDateTime;

/**
 * Wires the services together and owns the shared state of one clinic session.
 *
 * <p>Keeping the wiring in one place is what makes the console and the tests use
 * exactly the same object graph.</p>
 */
public class ClinicApplication {

    private final PatientService patients = new PatientService();
    private final DoctorService doctors = new DoctorService();
    private final AppointmentNotifier notifier = new AppointmentNotifier();
    private final AppointmentService appointments = new AppointmentService(patients, doctors, notifier);
    private final AnalyticsService analytics = new AnalyticsService();
    private final AIHelper aiHelper = new AIHelper();
    private final PersistenceService persistence;
    private final ReminderScheduler reminders;

    /**
     * Builds one clinic session: services, observer and, when asked, the saved data.
     *
     * @param options the command-line switches for this run
     */
    public ClinicApplication(CliOptions options) {
        this.persistence = new PersistenceService(options.dataDir());
        this.reminders = new ReminderScheduler(notifier);
        this.notifier.register(new ConsoleAppointmentObserver());
        if (options.loadData()) {
            int loaded = persistence.loadAll(patients, doctors, appointments);
            System.out.println("Loaded " + loaded + " records from " + options.dataDir().toAbsolutePath());
        }
    }

    /** @return the patient registry */
    public PatientService patients() {
        return patients;
    }

    /** @return the doctor registry */
    public DoctorService doctors() {
        return doctors;
    }

    /** @return the appointment service */
    public AppointmentService appointments() {
        return appointments;
    }

    /** @return the reporting service */
    public AnalyticsService analytics() {
        return analytics;
    }

    /** @return the rule-based symptom and slot helper */
    public AIHelper aiHelper() {
        return aiHelper;
    }

    /** @return the CSV and snapshot persistence layer */
    public PersistenceService persistence() {
        return persistence;
    }

    /** @return the subject that publishes appointment events */
    public AppointmentNotifier notifier() {
        return notifier;
    }

    /** @return the timer that fires appointment reminders */
    public ReminderScheduler reminders() {
        return reminders;
    }

    /**
     * Writes the CSV files and the serialization snapshot for the whole clinic.
     */
    public void saveAll() {
        persistence.savePatients(patients.all());
        persistence.saveDoctors(doctors.all());
        persistence.saveAppointments(appointments.all());
        persistence.saveSnapshot(patients, doctors, appointments);
    }

    /** Stops the reminder timer so the process can exit. */
    public void shutdown() {
        reminders.shutdown();
    }

    /** Adds a small, realistic data set so the console is usable straight away. */
    public void seedDemoData() {
        if (!doctors.all().isEmpty() || !patients.all().isEmpty()) {
            return;
        }
        Doctor mehra = doctors.register("Anita Mehra", 41, "FEMALE", "9810012345", "anita.mehra@meditrack.in",
                Specialization.CARDIOLOGY, 1500.0, 14);
        Doctor rao = doctors.register("Vikram Rao", 36, "MALE", "9810012346", "vikram.rao@meditrack.in",
                Specialization.DERMATOLOGY, 900.0, 9);
        doctors.register("Neha Kapoor", 29, "FEMALE", "9810012347", "neha.kapoor@meditrack.in",
                Specialization.GENERAL_MEDICINE, 500.0, 4);
        doctors.register("Imran Sheikh", 52, "MALE", "9810012348", "imran.sheikh@meditrack.in",
                Specialization.ORTHOPAEDICS, 1200.0, 22);

        Patient aarti = patients.register("Aarti Sharma", 34, "FEMALE", "9820011122", "aarti.sharma@example.com",
                new Address("12 Palm Grove", "Gurugram", "Haryana", "122001"));
        aarti.addAllergy("penicillin");
        aarti.addMedicalHistory("Hypertension diagnosed 2024");

        Patient rohit = patients.register("Rohit Verma", 67, "MALE", "9820011123", "rohit.verma@example.com",
                new Address("7 Rose Lane", "Gurugram", "Haryana", "122002"));
        rohit.addMedicalHistory("Knee replacement 2021");

        patients.register("Meera Iyer", 28, "FEMALE", "9820011124", "meera.iyer@example.com",
                new Address("44 Lake Road", "Gurugram", "Haryana", "122003"));

        LocalDateTime base = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0).plusDays(1)
                .withHour(10);
        Appointment first = appointments.book(aarti.getId(), mehra.getId(), base, "chest pain on exertion");
        appointments.confirm(first.getId());
        Appointment second = appointments.book(rohit.getId(), rao.getId(), base.plusHours(2), "skin rash");
        appointments.confirm(second.getId());
        System.out.println("Seeded demo data: " + doctors.count() + " doctors, " + patients.count()
                + " patients, " + appointments.count() + " appointments.");
        System.out.println("Tax rate: " + Constants.DEFAULT_TAX_RATE);
    }
}
