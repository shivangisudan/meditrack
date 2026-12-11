package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.Address;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.ConsultationBill;
import com.airtribe.meditrack.entity.DiscountedBill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.InsuranceBill;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.SlotUnavailableException;
import com.airtribe.meditrack.service.AnalyticsService;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.service.PersistenceService;
import com.airtribe.meditrack.service.billing.BillingStrategy;
import com.airtribe.meditrack.service.billing.InsuranceBillingStrategy;
import com.airtribe.meditrack.service.billing.SeniorCitizenBillingStrategy;
import com.airtribe.meditrack.service.billing.StandardBillingStrategy;
import com.airtribe.meditrack.service.notification.AppointmentEvent;
import com.airtribe.meditrack.service.notification.AppointmentNotifier;
import com.airtribe.meditrack.service.notification.AppointmentObserver;
import com.airtribe.meditrack.service.notification.ReminderScheduler;
import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.EntityType;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manual test runner: no JUnit, no build tool, just assertions with a readable
 * report. Run it with
 * {@code java -cp out com.airtribe.meditrack.test.TestRunner}; the process exits
 * non-zero when a test fails.
 */
public final class TestRunner {

    private static int passed;
    private static final List<String> failures = new ArrayList<>();

    /**
     * Runs every check and exits with status 1 when one fails.
     *
     * @param args not used
     * @throws Exception when a check itself throws unexpectedly
     */
    public static void main(String[] args) throws Exception {
        validationTests();
        enumTests();
        inheritanceAndPolymorphismTests();
        deepCloneTests();
        immutabilityTests();
        equalityTests();
        dataStoreTests();
        idGeneratorTests();
        appointmentWorkflowTests();
        billingTests();
        observerAndReminderTests();
        persistenceTests();
        streamAnalyticsTests();
        dateAndAiTests();

        System.out.println();
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failures.size());
        for (String failure : failures) {
            System.out.println("  FAILED: " + failure);
        }
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------ tests

    private static void validationTests() {
        check("valid name accepted", () -> {
            equal("Aarti Sharma", Validator.validateName("  Aarti Sharma "));
        });
        check("empty name rejected", () -> {
            InvalidDataException ex = expectThrows(InvalidDataException.class, () -> Validator.validateName(" "));
            equal("name", ex.getField());
        });
        check("age out of range rejected", () -> {
            InvalidDataException ex = expectThrows(InvalidDataException.class, () -> Validator.validateAge(0));
            equal("age", ex.getField());
        });
        check("bad email rejected", () -> {
            expectThrows(InvalidDataException.class, () -> Validator.validateEmail("not-an-email"));
        });
        check("phone with country code accepted", () -> {
            equal("+919205212406", Validator.validatePhone(" +919205212406 "));
        });
        check("negative fee rejected", () -> {
            expectThrows(InvalidDataException.class, () -> Validator.validateFee(-1));
        });
        check("null requirement carries field", () -> {
            InvalidDataException ex = expectThrows(InvalidDataException.class,
                    () -> Validator.requireNonNull(null, "doctor"));
            equal("doctor", ex.getField());
        });
        check("exception chaining keeps the cause", () -> {
            InvalidDataException ex = expectThrows(InvalidDataException.class,
                    () -> DateUtil.parseDateTime("not-a-date"));
            isTrue(ex.getCause() instanceof java.time.format.DateTimeParseException,
                    "cause should be DateTimeParseException");
        });
    }

    private static void enumTests() {
        check("specialization parses by name and label", () -> {
            equal(Specialization.CARDIOLOGY, Specialization.fromString("cardiology"));
            equal(Specialization.GENERAL_MEDICINE, Specialization.fromString("General Medicine"));
        });
        check("unknown specialization rejected", () -> {
            expectThrows(InvalidDataException.class, () -> Specialization.fromString("astrology"));
        });
        check("appointment status transitions", () -> {
            isTrue(AppointmentStatus.PENDING.canTransitionTo(AppointmentStatus.CONFIRMED), "pending to confirmed");
            isTrue(!AppointmentStatus.CANCELLED.canTransitionTo(AppointmentStatus.CONFIRMED), "cancelled is final");
            isTrue(AppointmentStatus.CONFIRMED.canTransitionTo(AppointmentStatus.COMPLETED), "confirmed to completed");
            isTrue(AppointmentStatus.CANCELLED.isFinal(), "cancelled should be final");
        });
    }

    private static void inheritanceAndPolymorphismTests() {
        check("doctor is a person is a medical entity", () -> {
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1500.0);
            isTrue(doctor instanceof Doctor, "doctor instance");
            isTrue(doctor instanceof com.airtribe.meditrack.entity.Person, "person instance");
            isTrue(doctor instanceof com.airtribe.meditrack.entity.MedicalEntity, "entity instance");
            equal("DOCTOR", doctor.getRole());
        });
        check("overloaded searchPatient resolves by argument type", () -> {
            PatientService patients = new PatientService();
            Patient aarti = patients.register("Aarti Sharma", 34, "FEMALE", "9820011122", "aarti@example.com",
                    new Address("12 Palm Grove", "Gurugram", "Haryana", "122001"));
            patients.register("Aarti Verma", 34, "FEMALE", "9820011123", "aartiv@example.com",
                    new Address("7 Rose Lane", "Gurugram", "Haryana", "122002"));
            patients.register("Rohit Verma", 67, "MALE", "9820011124", "rohit@example.com",
                    new Address("9 Lake Road", "Gurugram", "Haryana", "122003"));
            equal(aarti.getId(), patients.searchPatient(aarti.getId()).getId());
            equal(2, patients.searchPatient("aarti", true).size());
            equal(1, patients.searchPatient("Aarti Sharma", false).size());
            equal(2, patients.searchPatient(34).size());
        });
        check("dynamic dispatch across bill types", () -> {
            Doctor doctor = sampleDoctor("Vikram Rao", Specialization.DERMATOLOGY, 1000.0);
            Patient patient = samplePatient("Rohit Verma", 67);
            Appointment appointment = new Appointment("APT-1", patient, doctor,
                    LocalDateTime.now().plusDays(1).withHour(11), "checkup");
            List<Bill> bills = new ArrayList<>();
            bills.add(appointment.generateBill(new StandardBillingStrategy()));
            bills.add(appointment.generateBill(new InsuranceBillingStrategy("Star Health", 0.5)));
            bills.add(appointment.generateBill(new SeniorCitizenBillingStrategy()));
            double standard = bills.get(0).getPayableAmount();
            double insured = bills.get(1).getPayableAmount();
            double senior = bills.get(2).getPayableAmount();
            isTrue(standard > insured, "insured payable should be lower than standard");
            isTrue(senior < standard, "senior citizen payable should be lower than standard");
            isTrue(bills.get(0) instanceof ConsultationBill, "standard bill type");
            isTrue(bills.get(1) instanceof InsuranceBill, "insurance bill type");
            isTrue(bills.get(2) instanceof DiscountedBill, "discount bill type");
        });
        check("payable default method adds tax", () -> {
            Doctor doctor = sampleDoctor("Neha Kapoor", Specialization.GENERAL_MEDICINE, 500.0);
            equal(590.0, doctor.amountWithTax(0.18));
        });
    }

    private static void deepCloneTests() {
        check("patient clone is a deep copy", () -> {
            Patient original = samplePatient("Aarti Sharma", 34);
            original.addAllergy("penicillin");
            original.addMedicalHistory("Hypertension");
            Patient copy = original.clone();
            copy.getAddress().setCity("Delhi");
            copy.addAllergy("sulfa");
            copy.addMedicalHistory("Asthma");
            equal("Gurugram", original.getAddress().getCity());
            equal(1, original.getAllergies().size());
            equal(1, original.getMedicalHistory().size());
            isTrue(copy.getAllergies().contains("sulfa"), "copy keeps its own allergies");
        });
        check("appointment clone clones the nested patient", () -> {
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1500.0);
            Patient patient = samplePatient("Meera Iyer", 28);
            Appointment original = new Appointment("APT-9", patient, doctor,
                    LocalDateTime.now().plusDays(2).withHour(10), "review");
            original.addNote("bring reports");
            Appointment copy = original.clone();
            copy.getPatient().getAddress().setCity("Mumbai");
            copy.getDoctor().setConsultationFee(9999.0);
            copy.addNote("second copy note");
            equal("Gurugram", original.getPatient().getAddress().getCity());
            equal(1500.0, original.getDoctor().getConsultationFee());
            equal(1, original.getNotes().size());
        });
    }

    private static void immutabilityTests() {
        check("bill summary is immutable", () -> {
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1000.0);
            Patient patient = samplePatient("Aarti Sharma", 34);
            Appointment appointment = new Appointment("APT-2", patient, doctor,
                    LocalDateTime.now().plusDays(1).withHour(12), "checkup");
            BillSummary summary = appointment.generateBill(new StandardBillingStrategy()).toSummary();
            expectThrows(UnsupportedOperationException.class, () -> summary.getLineItems().add("hack"));
            for (Field field : BillSummary.class.getDeclaredFields()) {
                isTrue(Modifier.isFinal(field.getModifiers()), "field should be final: " + field.getName());
            }
            isTrue(Modifier.isFinal(BillSummary.class.getModifiers()), "class should be final");
            isTrue(summary.getTotalAmount() > 0, "total should be positive");
        });
    }

    private static void equalityTests() {
        check("equals and hashCode follow the id", () -> {
            Doctor first = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1500.0);
            Doctor second = new Doctor(first.getId(), first.getName(), first.getAge(), first.getGender(),
                    first.getPhone(), first.getEmail(), first.getSpecialization(),
                    first.getConsultationFee(), first.getYearsOfExperience());
            equal(first, second);
            equal(first.hashCode(), second.hashCode());
            Set<Doctor> set = new HashSet<>();
            set.add(first);
            set.add(second);
            equal(1, set.size());
        });
    }

    private static void dataStoreTests() {
        check("data store rejects duplicates and iterates", () -> {
            DataStore<Patient> store = new DataStore<>();
            Patient patient = samplePatient("Aarti Sharma", 34);
            store.add(patient);
            expectThrows(InvalidDataException.class, () -> store.add(patient));
            int seen = 0;
            for (Patient ignored : store) {
                seen++;
            }
            equal(1, seen);
            equal(1, store.filter(p -> p.getAge() == 34).size());
        });
        check("data store stays consistent under concurrent writes", () -> {
            DataStore<Patient> store = new DataStore<>();
            int threads = 4;
            int perThread = 100;
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(threads);
            AtomicInteger errors = new AtomicInteger();
            for (int t = 0; t < threads; t++) {
                final int threadIndex = t;
                new Thread(() -> {
                    try {
                        start.await();
                        for (int i = 0; i < perThread; i++) {
                            String id = "PAT-" + threadIndex + "-" + i;
                            String name = "Patient " + letters(threadIndex) + letters(i);
                            store.add(new Patient(id, name, 30, "FEMALE",
                                    "98200111" + String.format("%02d", i % 100), "p" + threadIndex + i + "@example.com",
                                    new Address("Line", "Gurugram", "Haryana", "122001")));
                        }
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        errors.incrementAndGet();
                    } finally {
                        done.countDown();
                    }
                }).start();
            }
            start.countDown();
            try {
                done.await();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            equal(0, errors.get());
            equal(threads * perThread, store.size());
        });
    }

    private static void idGeneratorTests() {
        check("singleton instances are stable", () -> {
            isTrue(IdGenerator.eager() == IdGenerator.eager(), "eager singleton identity");
            isTrue(IdGenerator.lazy() == IdGenerator.lazy(), "lazy singleton identity");
        });
        check("ids are unique across threads", () -> {
            IdGenerator generator = IdGenerator.eager();
            int threads = 4;
            int perThread = 250;
            Set<String> ids = Collections.synchronizedSet(new HashSet<>());
            CountDownLatch start = new CountDownLatch(1);
            CountDownLatch done = new CountDownLatch(threads);
            for (int t = 0; t < threads; t++) {
                new Thread(() -> {
                    try {
                        start.await();
                        for (int i = 0; i < perThread; i++) {
                            ids.add(generator.nextId(EntityType.APPOINTMENT));
                        }
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    } finally {
                        done.countDown();
                    }
                }).start();
            }
            start.countDown();
            done.await();
            equal(threads * perThread, ids.size());
        });
    }

    private static void appointmentWorkflowTests() {
        check("booking, confirming, completing and cancelling", () -> {
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentNotifier notifier = new AppointmentNotifier();
            AppointmentService appointments = new AppointmentService(patients, doctors, notifier);
            Patient patient = patients.register("Aarti Sharma", 34, "FEMALE", "9820011122", "aarti@example.com",
                    new Address("12 Palm Grove", "Gurugram", "Haryana", "122001"));
            Doctor doctor = doctors.register("Anita Mehra", 41, "FEMALE", "9810012345", "anita@example.com",
                    Specialization.CARDIOLOGY, 1500.0, 14);
            LocalDateTime slot = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
            Appointment appointment = appointments.book(patient.getId(), doctor.getId(), slot, "chest pain");
            equal(AppointmentStatus.PENDING, appointment.getStatus());
            appointments.confirm(appointment.getId());
            equal(AppointmentStatus.CONFIRMED, appointment.getStatus());
            appointments.complete(appointment.getId());
            equal(AppointmentStatus.COMPLETED, appointment.getStatus());
            expectThrows(InvalidDataException.class, () -> appointments.cancel(appointment.getId()));
        });
        check("double booking is rejected", () -> {
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentService appointments = new AppointmentService(patients, doctors, new AppointmentNotifier());
            Patient patient = patients.register("Rohit Verma", 67, "MALE", "9820011123", "rohit@example.com",
                    new Address("7 Rose Lane", "Gurugram", "Haryana", "122002"));
            Doctor doctor = doctors.register("Vikram Rao", 36, "MALE", "9810012346", "vikram@example.com",
                    Specialization.DERMATOLOGY, 900.0, 9);
            LocalDateTime slot = LocalDateTime.now().plusDays(3).withHour(11).withMinute(0).withSecond(0).withNano(0);
            appointments.book(patient.getId(), doctor.getId(), slot, "rash");
            expectThrows(SlotUnavailableException.class,
                    () -> appointments.book(patient.getId(), doctor.getId(), slot, "second visit"));
        });
        check("unknown appointment id raises the custom exception", () -> {
            AppointmentService appointments = new AppointmentService(new PatientService(),
                    new DoctorService(), new AppointmentNotifier());
            AppointmentNotFoundException ex = expectThrows(AppointmentNotFoundException.class,
                    () -> appointments.getById("APT-404"));
            equal("APT-404", ex.getAppointmentId());
        });
        check("past slot rejected", () -> {
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentService appointments = new AppointmentService(patients, doctors, new AppointmentNotifier());
            Patient patient = patients.register("Meera Iyer", 28, "FEMALE", "9820011124", "meera@example.com",
                    new Address("44 Lake Road", "Gurugram", "Haryana", "122003"));
            Doctor doctor = doctors.register("Neha Kapoor", 29, "FEMALE", "9810012347", "neha@example.com",
                    Specialization.GENERAL_MEDICINE, 500.0, 4);
            expectThrows(InvalidDataException.class, () -> appointments.book(patient.getId(), doctor.getId(),
                    LocalDateTime.now().minusDays(1).withHour(10), "old"));
        });
    }

    private static void billingTests() {
        check("standard billing adds 18 percent tax", () -> {
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1000.0);
            Appointment appointment = new Appointment("APT-3", samplePatient("Aarti Sharma", 34), doctor,
                    LocalDateTime.now().plusDays(1).withHour(10), "checkup");
            Bill bill = appointment.generateBill(new StandardBillingStrategy());
            equal(1000.0, bill.getBaseAmount());
            equal(180.0, bill.getTaxAmount());
            equal(1180.0, bill.getPayableAmount());
        });
        check("insurance billing splits the total", () -> {
            Doctor doctor = sampleDoctor("Vikram Rao", Specialization.DERMATOLOGY, 1000.0);
            Appointment appointment = new Appointment("APT-4", samplePatient("Rohit Verma", 67), doctor,
                    LocalDateTime.now().plusDays(1).withHour(11), "rash");
            InsuranceBill bill = (InsuranceBill) appointment.generateBill(new InsuranceBillingStrategy("Star", 0.7));
            equal(1180.0, bill.getTotalAmount());
            equal(826.0, bill.getInsurerShare());
            equal(354.0, bill.getPayableAmount());
        });
        check("senior citizen gets the concession", () -> {
            Doctor doctor = sampleDoctor("Imran Sheikh", Specialization.ORTHOPAEDICS, 1000.0);
            Patient senior = samplePatient("Rohit Verma", 67);
            Appointment appointment = new Appointment("APT-5", senior, doctor,
                    LocalDateTime.now().plusDays(1).withHour(12), "knee pain");
            Bill bill = appointment.generateBill(new SeniorCitizenBillingStrategy());
            equal(100.0, bill.getDiscountAmount());
            equal(1080.0, bill.getPayableAmount());
        });
        check("walk-in billing goes through the doctor", () -> {
            Doctor doctor = sampleDoctor("Neha Kapoor", Specialization.GENERAL_MEDICINE, 500.0);
            Bill bill = doctor.generateBill(new StandardBillingStrategy());
            equal("WALK-IN", bill.getAppointmentId());
            equal(590.0, bill.getPayableAmount());
        });
    }

    private static void observerAndReminderTests() {
        check("observers receive appointment events", () -> {
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentNotifier notifier = new AppointmentNotifier();
            List<AppointmentEvent.Type> seen = new ArrayList<>();
            notifier.register(event -> seen.add(event.getType()));
            AppointmentService appointments = new AppointmentService(patients, doctors, notifier);
            Patient patient = patients.register("Aarti Sharma", 34, "FEMALE", "9820011122", "aarti@example.com",
                    new Address("12 Palm Grove", "Gurugram", "Haryana", "122001"));
            Doctor doctor = doctors.register("Anita Mehra", 41, "FEMALE", "9810012345", "anita@example.com",
                    Specialization.CARDIOLOGY, 1500.0, 14);
            LocalDateTime slot = LocalDateTime.now().plusDays(1).withHour(15).withMinute(0).withSecond(0).withNano(0);
            Appointment appointment = appointments.book(patient.getId(), doctor.getId(), slot, "review");
            appointments.confirm(appointment.getId());
            appointments.cancel(appointment.getId());
            equal(List.of(AppointmentEvent.Type.CREATED, AppointmentEvent.Type.CONFIRMED,
                    AppointmentEvent.Type.CANCELLED), seen);
        });
        check("timer task fires a reminder on its own thread", () -> {
            AppointmentNotifier notifier = new AppointmentNotifier();
            AtomicInteger reminders = new AtomicInteger();
            AppointmentObserver observer = event -> {
                if (event.getType() == AppointmentEvent.Type.REMINDER) {
                    reminders.incrementAndGet();
                }
            };
            notifier.register(observer);
            ReminderScheduler scheduler = new ReminderScheduler(notifier);
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1500.0);
            Appointment appointment = new Appointment("APT-6", samplePatient("Aarti Sharma", 34), doctor,
                    LocalDateTime.now().plusDays(1).withHour(10), "reminder test");
            scheduler.scheduleReminder(appointment, 50);
            long deadline = System.currentTimeMillis() + 3000;
            while (reminders.get() == 0 && System.currentTimeMillis() < deadline) {
                sleep(20);
            }
            scheduler.shutdown();
            equal(1, reminders.get());
            equal(1, scheduler.getFiredReminders().size());
        });
    }

    private static void persistenceTests() {
        check("CSV round trip restores patients, doctors and appointments", () -> {
            Path tempDir = Files.createTempDirectory("meditrack-test");
            PatientService patients = new PatientService();
            DoctorService doctors = new DoctorService();
            AppointmentService appointments = new AppointmentService(patients, doctors, new AppointmentNotifier());
            Patient patient = patients.register("Aarti Sharma", 34, "FEMALE", "9820011122", "aarti@example.com",
                    new Address("12 Palm Grove", "Gurugram", "Haryana", "122001"));
            patient.addAllergy("penicillin");
            Doctor doctor = doctors.register("Anita Mehra", 41, "FEMALE", "9810012345", "anita@example.com",
                    Specialization.CARDIOLOGY, 1500.0, 14);
            LocalDateTime slot = LocalDateTime.now().plusDays(1).withHour(16).withMinute(0).withSecond(0).withNano(0);
            appointments.book(patient.getId(), doctor.getId(), slot, "chest pain, breathless");

            PersistenceService writer = new PersistenceService(tempDir);
            writer.savePatients(patients.all());
            writer.saveDoctors(doctors.all());
            writer.saveAppointments(appointments.all());
            writer.saveSnapshot(patients, doctors, appointments);

            PatientService loadedPatients = new PatientService();
            DoctorService loadedDoctors = new DoctorService();
            AppointmentService loadedAppointments = new AppointmentService(loadedPatients, loadedDoctors,
                    new AppointmentNotifier());
            PersistenceService reader = new PersistenceService(tempDir);
            int loaded = reader.loadAll(loadedPatients, loadedDoctors, loadedAppointments);
            equal(3, loaded);
            equal("Aarti Sharma", loadedPatients.all().get(0).getName());
            equal(1, loadedPatients.all().get(0).getAllergies().size());
            equal(Specialization.CARDIOLOGY, loadedDoctors.all().get(0).getSpecialization());
            equal("chest pain, breathless", loadedAppointments.all().get(0).getReason());

            PatientService snapshotPatients = new PatientService();
            DoctorService snapshotDoctors = new DoctorService();
            AppointmentService snapshotAppointments = new AppointmentService(snapshotPatients, snapshotDoctors,
                    new AppointmentNotifier());
            int fromSnapshot = reader.loadSnapshot(snapshotPatients, snapshotDoctors, snapshotAppointments);
            equal(3, fromSnapshot);
            equal("Aarti Sharma", snapshotPatients.all().get(0).getName());
        });
        check("CSV escapes commas and quotes", () -> {
            String escaped = CSVUtil.escape("chest pain, breathless \"mild\"");
            String[] parsed = CSVUtil.parseLine("a," + escaped + ",c");
            equal(3, parsed.length);
            equal("chest pain, breathless \"mild\"", parsed[1]);
        });
        check("bad numeric CSV value chains the cause", () -> {
            Path tempDir = Files.createTempDirectory("meditrack-bad");
            Path file = tempDir.resolve("patients.csv");
            Files.write(file, List.of(
                    String.join(",", PersistenceService.PATIENT_HEADER),
                    "PAT-1,Test Patient,notanumber,FEMALE,9820011122,t@example.com,Line,City,State,122001,,,2026-12-11T10:00"));
            PersistenceService reader = new PersistenceService(tempDir);
            expectThrows(RuntimeException.class, () -> reader.loadPatients(new PatientService()));
        });
    }

    private static void streamAnalyticsTests() {
        check("stream analytics summarise the clinic", () -> {
            AnalyticsService analytics = new AnalyticsService();
            Doctor anita = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1000.0);
            Doctor vikram = sampleDoctor("Vikram Rao", Specialization.DERMATOLOGY, 500.0);
            Patient aarti = samplePatient("Aarti Sharma", 34);
            Patient rohit = samplePatient("Rohit Verma", 67);
            LocalDateTime base = LocalDateTime.now().plusDays(1).withHour(10);
            List<Appointment> appointments = new ArrayList<>();
            appointments.add(completed(new Appointment("APT-A", aarti, anita, base, "one")));
            appointments.add(completed(new Appointment("APT-B", rohit, anita, base.plusHours(1), "two")));
            appointments.add(completed(new Appointment("APT-C", aarti, vikram, base.plusHours(2), "three")));
            appointments.add(new Appointment("APT-D", aarti, vikram, base.plusHours(3), "pending"));

            Map<String, Long> perDoctor = analytics.appointmentsPerDoctor(appointments);
            isTrue(perDoctor.get("Anita Mehra") == 2L, "Anita should have 2 appointments");
            isTrue(perDoctor.get("Vikram Rao") == 2L, "Vikram should have 2 appointments");
            equal(750.0, analytics.averageConsultationFee(List.of(anita, vikram)).getAsDouble());
            equal(1, analytics.doctorsBySpecialization(List.of(anita, vikram), Specialization.CARDIOLOGY).size());
            equal(1, analytics.busiestPatients(appointments, 1).size());
            double total = analytics.totalBilled(appointments, new StandardBillingStrategy());
            isTrue(total > 0, "completed visits should produce revenue");
        });
    }

    private static void dateAndAiTests() {
        check("slot helpers round up and respect clinic hours", () -> {
            LocalDateTime rounded = DateUtil.roundUpToSlot(LocalDateTime.of(2026, 12, 15, 9, 7));
            equal(LocalDateTime.of(2026, 12, 15, 9, 30), rounded);
            isTrue(DateUtil.isWithinClinicHours(LocalDateTime.of(2026, 12, 15, 9, 0)), "opening time is inside");
            isTrue(!DateUtil.isWithinClinicHours(LocalDateTime.of(2026, 12, 15, 19, 0)), "evening is outside");
            equal(LocalDateTime.of(2026, 12, 15, 10, 0),
                    DateUtil.parseDateTime("15-12-2026 10:00"));
            equal(0, DateUtil.slotNumber(LocalDateTime.of(2026, 12, 15, 9, 0)));
            equal(5, DateUtil.slotNumber(LocalDateTime.of(2026, 12, 15, 11, 30)));
        });
        check("AI helper maps symptoms to a specialisation", () -> {
            AIHelper helper = new AIHelper();
            equal(Specialization.CARDIOLOGY, helper.recommendSpecialization("chest pain and breathless"));
            equal(Specialization.DERMATOLOGY, helper.recommendSpecialization("itchy rash on the arm"));
            equal(Specialization.GENERAL_MEDICINE, helper.recommendSpecialization("feeling tired"));
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1000.0);
            equal(doctor.getId(), helper.recommendDoctor(List.of(doctor), "chest pain").getId());
        });
        check("AI helper suggests free slots", () -> {
            AIHelper helper = new AIHelper();
            Doctor doctor = sampleDoctor("Anita Mehra", Specialization.CARDIOLOGY, 1000.0);
            LocalDateTime from = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
            Appointment booked = new Appointment("APT-X", samplePatient("Aarti Sharma", 34), doctor, from, "taken");
            List<LocalDateTime> slots = helper.suggestSlots(doctor, List.of(booked), from, 3);
            equal(3, slots.size());
            isTrue(!slots.contains(from), "booked slot must not be suggested");
        });
    }

    // ---------------------------------------------------------------- helpers

    private static Appointment completed(Appointment appointment) {
        appointment.changeStatus(AppointmentStatus.CONFIRMED);
        appointment.changeStatus(AppointmentStatus.COMPLETED);
        return appointment;
    }

    private static Doctor sampleDoctor(String name, Specialization specialization, double fee) {
        return new Doctor("DOC-" + Math.abs(name.hashCode() % 900 + 100), name, 40, "FEMALE",
                "9810012345", "doctor" + Math.abs(name.hashCode() % 1000) + "@meditrack.in",
                specialization, fee, 10);
    }

    private static Patient samplePatient(String name, int age) {
        return new Patient("PAT-" + Math.abs(name.hashCode() % 900 + 100), name, age, "FEMALE",
                "9820011122", "patient" + Math.abs(name.hashCode() % 1000) + "@example.com",
                new Address("12 Palm Grove", "Gurugram", "Haryana", "122001"));
    }

    /** Builds a letters-only token, because patient names reject digits. */
    private static String letters(int value) {
        StringBuilder builder = new StringBuilder();
        int remaining = value;
        do {
            builder.append((char) ('A' + (remaining % 26)));
            remaining /= 26;
        } while (remaining > 0);
        return builder.toString();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    // ------------------------------------------------------------- assertions

    private static void check(String name, ThrowingRunnable body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable ex) {
            failures.add(name + " -> " + ex);
            System.out.println("FAIL  " + name + " -> " + ex);
        }
    }

    private static <T extends Throwable> T expectThrows(Class<T> expected, ThrowingRunnable body) {
        try {
            body.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return expected.cast(actual);
            }
            throw new AssertionError("expected " + expected.getSimpleName() + " but got " + actual, actual);
        }
        throw new AssertionError("expected " + expected.getSimpleName() + " but nothing was thrown");
    }

    private static void equal(Object expected, Object actual) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void equal(double expected, double actual) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
