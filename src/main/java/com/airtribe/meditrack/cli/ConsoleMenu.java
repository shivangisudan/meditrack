package com.airtribe.meditrack.cli;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Address;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.DoctorNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.PatientNotFoundException;
import com.airtribe.meditrack.exception.SlotUnavailableException;
import com.airtribe.meditrack.service.billing.BillingStrategy;
import com.airtribe.meditrack.service.billing.InsuranceBillingStrategy;
import com.airtribe.meditrack.service.billing.SeniorCitizenBillingStrategy;
import com.airtribe.meditrack.service.billing.StandardBillingStrategy;
import com.airtribe.meditrack.util.DateUtil;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Menu-driven console UI. */
public class ConsoleMenu {

    private final ClinicApplication app;
    private final Scanner scanner;

    /**
     * Creates the menu for one clinic session.
     *
     * @param app the wired application the menu talks to
     */
    public ConsoleMenu(ClinicApplication app) {
        this.app = app;
        this.scanner = new Scanner(System.in);
    }

    /** Scripted walkthrough used by {@code --demo} and by the manual test runner. */
    public void runDemo() {
        System.out.println();
        System.out.println("=== MediTrack demo ===");
        listDoctors();
        listPatients();

        List<Doctor> available = app.doctors().availableDoctors();
        List<Patient> allPatients = app.patients().all();
        if (available.isEmpty() || allPatients.isEmpty()) {
            System.out.println("Nothing to demo: no doctors or patients registered.");
            return;
        }
        Patient patient = allPatients.stream()
                .max(java.util.Comparator.comparingInt(Patient::getAge))
                .orElse(allPatients.get(0));
        Doctor doctor = available.get(0);
        LocalDateTime slot = DateUtil.roundUpToSlot(LocalDateTime.now().plusDays(2)).withHour(11);
        Appointment appointment = app.appointments().book(patient.getId(), doctor.getId(), slot, "demo visit");
        app.appointments().confirm(appointment.getId());
        System.out.println("Booked: " + appointment.getSummary());

        Bill standard = appointment.generateBill(new StandardBillingStrategy());
        Bill insured = appointment.generateBill(new InsuranceBillingStrategy("Star Health", 0.7));
        Bill senior = appointment.generateBill(new SeniorCitizenBillingStrategy());
        System.out.println("Bills: " + standard);
        System.out.println("       " + insured + " payable " + insured.getPayableAmount());
        System.out.println("       " + senior + " payable " + senior.getPayableAmount());
        System.out.println("Bill summary (immutable): " + standard.toSummary());

        System.out.println("AI suggestion for 'chest pain and breathless': "
                + app.aiHelper().recommendSpecialization("chest pain and breathless").getLabel());
        System.out.println("Next free slots: "
                + app.aiHelper().suggestSlots(doctor, app.appointments().all(),
                LocalDateTime.now().plusDays(2).withHour(9), 3));

        // The demo visit is marked completed so the revenue view has something to show.
        app.appointments().complete(appointment.getId());
        showAnalytics();
        printJavaBasicsDemo();
    }

    /** Runnable demonstration of the Java basics the brief asks to show. */
    public void printJavaBasicsDemo() {
        int age = 34;
        long ageAsLong = age;              // widening int -> long, no cast needed
        double ageAsDouble = ageAsLong;    // widening long -> double, no cast needed
        double fee = 499.87;
        int truncatedFee = (int) fee;      // narrowing double -> int, cast required
        int letterA = 'A';                 // char widened to int
        System.out.println();
        System.out.println("=== Java basics ===");
        System.out.println("static scope:    Constants.DEFAULT_TAX_RATE = " + Constants.DEFAULT_TAX_RATE
                + ", set once in a static block, one copy per JVM");
        System.out.println("instance scope:  every ClinicApplication owns its own services and data");
        System.out.println("access:          private Person.name with public getters and setters,"
                + " public getSummary(), private Validator helpers");
        System.out.println("widening cast:   int " + age + " -> long " + ageAsLong
                + " -> double " + ageAsDouble + " (implicit)");
        System.out.println("narrowing cast:  (int) " + fee + " = " + truncatedFee
                + " (explicit, fraction dropped)");
        System.out.println("char to int:     (int) 'A' = " + letterA);
        System.out.println("slot number:     " + DateUtil.slotNumber(LocalDateTime.now().withHour(11).withMinute(30))
                + " for 11:30 with " + Constants.SLOT_MINUTES + " minute slots");
    }

    /** Prints the numbered menu, called by the loop in {@code Main}. */
    public void printMenu() {
        System.out.println();
        System.out.println("=== MediTrack ===");
        System.out.println("1  List doctors");
        System.out.println("2  List patients");
        System.out.println("3  Register patient");
        System.out.println("4  Register doctor");
        System.out.println("5  Book appointment");
        System.out.println("6  View appointments");
        System.out.println("7  Cancel appointment");
        System.out.println("8  Generate bill");
        System.out.println("9  Analytics");
        System.out.println("10 AI doctor recommendation");
        System.out.println("11 Save all data");
        System.out.println("0  Exit");
    }

    /**
     * Prints a label and reads one line from the keyboard.
     *
     * @param label the question shown to the user
     * @return the trimmed answer, or {@code 0} at end of input
     */
    public String prompt(String label) {
        System.out.print(label + ": ");
        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim();
    }

    /** Menu option 1: prints every doctor, cheapest fee first. */
    public void listDoctors() {
        List<Doctor> doctors = app.doctors().sortedByFee();
        System.out.println("Doctors (" + doctors.size() + "):");
        doctors.forEach(doctor -> System.out.println("  " + doctor.getSummary()));
    }

    /** Menu option 2: prints every patient, sorted by name. */
    public void listPatients() {
        List<Patient> patients = app.patients().sortedByName();
        System.out.println("Patients (" + patients.size() + "):");
        patients.forEach(patient -> System.out.println("  " + patient.getSummary()));
    }

    /** Menu option 3: reads the fields of a new patient and registers it. */
    public void registerPatient() {
        String name = prompt("Name");
        int age = Integer.parseInt(prompt("Age"));
        String gender = prompt("Gender (MALE/FEMALE/OTHER)");
        String phone = prompt("Phone");
        String email = prompt("Email");
        String line1 = prompt("Address line");
        String city = prompt("City");
        String state = prompt("State");
        String pincode = prompt("Pincode");
        Patient patient = app.patients().register(name, age, gender, phone, email,
                new Address(line1, city, state, pincode));
        System.out.println("Registered " + patient.getSummary());
    }

    /** Menu option 4: reads the fields of a new doctor and registers it. */
    public void registerDoctor() {
        String name = prompt("Name");
        int age = Integer.parseInt(prompt("Age"));
        String gender = prompt("Gender (MALE/FEMALE/OTHER)");
        String phone = prompt("Phone");
        String email = prompt("Email");
        Specialization specialization = Specialization.fromString(prompt("Specialization"));
        double fee = Double.parseDouble(prompt("Consultation fee"));
        int years = Integer.parseInt(prompt("Years of experience"));
        Doctor doctor = app.doctors().register(name, age, gender, phone, email, specialization, fee, years);
        System.out.println("Registered " + doctor.getSummary());
    }

    /** Menu option 5: books a visit for a patient with a doctor. */
    public void bookAppointment() {
        String patientId = prompt("Patient id");
        String doctorId = prompt("Doctor id");
        LocalDateTime slot = DateUtil.parseDateTime(prompt("Slot (dd-MM-yyyy HH:mm)"));
        String reason = prompt("Reason");
        Appointment appointment = app.appointments().book(patientId, doctorId, slot, reason);
        System.out.println("Booked " + appointment.getSummary());
    }

    /** Menu option 6: lists appointments by doctor, by patient, upcoming or all. */
    public void viewAppointments() {
        System.out.println("1 by doctor  2 by patient  3 upcoming  4 all");
        String choice = prompt("View");
        List<Appointment> appointments;
        switch (choice) {
            case "1":
                appointments = app.appointments().byDoctor(prompt("Doctor id"));
                break;
            case "2":
                appointments = app.appointments().byPatient(prompt("Patient id"));
                break;
            case "3":
                appointments = app.appointments().upcoming();
                break;
            default:
                appointments = app.appointments().all();
        }
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(appointment -> System.out.println("  " + appointment.getSummary()));
    }

    /** Menu option 7: cancels an appointment by id. */
    public void cancelAppointment() {
        String id = prompt("Appointment id");
        Appointment appointment = app.appointments().cancel(id);
        System.out.println("Cancelled " + appointment.getSummary());
    }

    /** Menu option 8: prices a visit with one of the three billing rules. */
    public void generateBill() {
        String id = prompt("Appointment id");
        Appointment appointment = app.appointments().getById(id);
        System.out.println("1 standard  2 insurance  3 senior citizen");
        BillingStrategy strategy;
        switch (prompt("Billing strategy")) {
            case "2":
                strategy = new InsuranceBillingStrategy(prompt("Insurer"),
                        Double.parseDouble(prompt("Coverage (0-1)")));
                break;
            case "3":
                strategy = new SeniorCitizenBillingStrategy();
                break;
            default:
                strategy = new StandardBillingStrategy();
        }
        Bill bill = appointment.generateBill(strategy);
        System.out.println(bill);
        System.out.println("Payable: " + bill.getPayableAmount()
                + " (tax " + Constants.DEFAULT_TAX_RATE * 100 + "%)");
        System.out.println(bill.toSummary());
    }

    /** Menu option 11: writes the CSV files and the serialization snapshot. */
    public void saveAll() {
        app.saveAll();
        System.out.println("Saved to " + app.persistence().dataDir().toAbsolutePath());
    }

    /** Menu option 9: prints the stream based reports. */
    public void showAnalytics() {
        List<Doctor> doctors = app.doctors().all();
        List<Appointment> appointments = app.appointments().all();
        System.out.println("Appointments per doctor: " + app.analytics().appointmentsPerDoctor(appointments));
        System.out.println("Average consultation fee: " + app.analytics().averageConsultationFee(doctors));
        System.out.println("Busiest patients: " + app.analytics().busiestPatients(appointments, 3));
        System.out.println("Appointments per month: " + app.analytics().appointmentsByMonth(appointments));
        Map<String, Double> revenue = app.analytics()
                .revenueBySpecialization(appointments, new StandardBillingStrategy());
        System.out.println("Revenue by specialisation (completed only): " + revenue);
    }

    /** Menu option 10: recommends a doctor from the symptoms the user types. */
    public void recommendDoctor() {
        String symptoms = prompt("Describe the symptoms");
        Specialization specialization = app.aiHelper().recommendSpecialization(symptoms);
        Doctor doctor = app.aiHelper().recommendDoctor(app.doctors().all(), symptoms);
        System.out.println("Suggested specialisation: " + specialization.getLabel());
        if (doctor == null) {
            System.out.println("No available doctor right now.");
            return;
        }
        System.out.println("Suggested doctor: " + doctor.getSummary());
        System.out.println("Next free slots: " + app.aiHelper().suggestSlots(doctor, app.appointments().all(),
                LocalDateTime.now().plusDays(1), 3));
    }
}
