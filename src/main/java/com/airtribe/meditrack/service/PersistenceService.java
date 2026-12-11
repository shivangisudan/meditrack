package com.airtribe.meditrack.service;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Address;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.PersistenceException;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.EntityType;
import com.airtribe.meditrack.util.IdGenerator;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * File I/O for the persistence bonus: CSV files for patients, doctors and
 * appointments, plus a Java serialization snapshot.
 *
 * <p>Every stream is opened in a try-with-resources block. CSV parse failures are
 * wrapped in {@link InvalidDataException} with the original
 * {@code NumberFormatException} attached as the cause, which is the exception
 * chaining part of the brief.</p>
 */
public class PersistenceService {

    /** Column names of {@code patients.csv}. */
    public static final String[] PATIENT_HEADER = {
            "id", "name", "age", "gender", "phone", "email", "line1", "city", "state", "pincode",
            "allergies", "history", "createdAt"
    };
    /** Column names of {@code doctors.csv}. */
    public static final String[] DOCTOR_HEADER = {
            "id", "name", "age", "gender", "phone", "email", "specialization", "fee", "years",
            "available", "createdAt"
    };
    /** Column names of {@code appointments.csv}. */
    public static final String[] APPOINTMENT_HEADER = {
            "id", "patientId", "doctorId", "slot", "status", "reason", "notes", "createdAt"
    };

    private final Path dataDir;

    /** Creates the service for the default {@code data} folder. */
    public PersistenceService() {
        this(Paths.get(Constants.DATA_DIR));
    }

    /**
     * Creates the service for a specific folder, which the tests use with a temporary one.
     *
     * @param dataDir folder holding the CSV files and the snapshot
     */
    public PersistenceService(Path dataDir) {
        this.dataDir = dataDir;
    }

    /** @return the folder this service reads and writes */
    public Path dataDir() {
        return dataDir;
    }

    // ------------------------------------------------------------------ CSV

    /**
     * Writes every patient to {@code patients.csv}.
     *
     * @param patients the patients to write
     */
    public void savePatients(List<Patient> patients) {
        List<String[]> rows = new ArrayList<>();
        for (Patient patient : patients) {
            Address address = patient.getAddress();
            rows.add(new String[]{
                    patient.getId(), patient.getName(), String.valueOf(patient.getAge()),
                    patient.getGender(), patient.getPhone(), patient.getEmail(),
                    address.getLine1(), address.getCity(), address.getState(), address.getPincode(),
                    CSVUtil.joinList(new ArrayList<>(patient.getAllergies())),
                    CSVUtil.joinList(patient.getMedicalHistory()),
                    DateUtil.formatIso(patient.getCreatedAt())
            });
        }
        CSVUtil.write(dataDir.resolve("patients.csv"), PATIENT_HEADER, rows);
    }

    /**
     * Writes every doctor to {@code doctors.csv}.
     *
     * @param doctors the doctors to write
     */
    public void saveDoctors(List<Doctor> doctors) {
        List<String[]> rows = new ArrayList<>();
        for (Doctor doctor : doctors) {
            rows.add(new String[]{
                    doctor.getId(), doctor.getName(), String.valueOf(doctor.getAge()), doctor.getGender(),
                    doctor.getPhone(), doctor.getEmail(), doctor.getSpecialization().name(),
                    String.valueOf(doctor.getConsultationFee()),
                    String.valueOf(doctor.getYearsOfExperience()),
                    String.valueOf(doctor.isAvailable()),
                    DateUtil.formatIso(doctor.getCreatedAt())
            });
        }
        CSVUtil.write(dataDir.resolve("doctors.csv"), DOCTOR_HEADER, rows);
    }

    /**
     * Writes every appointment to {@code appointments.csv}.
     *
     * @param appointments the appointments to write
     */
    public void saveAppointments(List<Appointment> appointments) {
        List<String[]> rows = new ArrayList<>();
        for (Appointment appointment : appointments) {
            rows.add(new String[]{
                    appointment.getId(), appointment.getPatient().getId(), appointment.getDoctor().getId(),
                    DateUtil.formatIso(appointment.getSlot()), appointment.getStatus().name(),
                    appointment.getReason(), CSVUtil.joinList(appointment.getNotes()),
                    DateUtil.formatIso(appointment.getCreatedAt())
            });
        }
        CSVUtil.write(dataDir.resolve("appointments.csv"), APPOINTMENT_HEADER, rows);
    }

    /** Loads patients and doctors into the services, then the appointments that reference them. */
    /**
     * Loads the three CSV files, skipping any file that is not there yet.
     *
     * @param patients     registry that receives the patients
     * @param doctors      registry that receives the doctors
     * @param appointments registry that receives the appointments
     * @return how many records were loaded
     */
    public int loadAll(PatientService patients, DoctorService doctors, AppointmentService appointments) {
        int loadedPatients = loadPatients(patients);
        int loadedDoctors = loadDoctors(doctors);
        int loadedAppointments = loadAppointments(patients, doctors, appointments);
        return loadedPatients + loadedDoctors + loadedAppointments;
    }

    /**
     * Loads {@code patients.csv} into the registry.
     *
     * @param patients registry that receives the patients
     * @return how many patients were loaded
     */
    public int loadPatients(PatientService patients) {
        List<String[]> rows = CSVUtil.read(dataDir.resolve("patients.csv"), PATIENT_HEADER);
        int count = 0;
        for (String[] row : rows) {
            try {
                Patient patient = new Patient(
                        row[0], row[1], parseInt(row[2], "age"), row[3], row[4], row[5],
                        new Address(row[6], row[7], row[8], row[9]));
                for (String allergy : CSVUtil.splitList(row[10])) {
                    patient.addAllergy(allergy);
                }
                for (String history : CSVUtil.splitList(row[11])) {
                    patient.addMedicalHistory(history);
                }
                patients.add(patient);
                IdGenerator.eager().ensureAbove(EntityType.PATIENT, suffixOf(row[0]));
                count++;
            } catch (RuntimeException ex) {
                throw new PersistenceException("Bad patient row: " + String.join(",", row), ex);
            }
        }
        return count;
    }

    /**
     * Loads {@code doctors.csv} into the registry.
     *
     * @param doctors registry that receives the doctors
     * @return how many doctors were loaded
     */
    public int loadDoctors(DoctorService doctors) {
        List<String[]> rows = CSVUtil.read(dataDir.resolve("doctors.csv"), DOCTOR_HEADER);
        int count = 0;
        for (String[] row : rows) {
            try {
                Doctor doctor = new Doctor(
                        row[0], row[1], parseInt(row[2], "age"), row[3], row[4], row[5],
                        Specialization.fromString(row[6]), parseDouble(row[7], "fee"),
                        parseInt(row[8], "yearsOfExperience"));
                doctor.setAvailable(Boolean.parseBoolean(row[9]));
                doctors.add(doctor);
                IdGenerator.eager().ensureAbove(EntityType.DOCTOR, suffixOf(row[0]));
                count++;
            } catch (RuntimeException ex) {
                throw new PersistenceException("Bad doctor row: " + String.join(",", row), ex);
            }
        }
        return count;
    }

    /**
     * Loads {@code appointments.csv}, resolving the patient and doctor ids it refers to.
     *
     * @param patients     registry used to resolve patient ids
     * @param doctors      registry used to resolve doctor ids
     * @param appointments registry that receives the appointments
     * @return how many appointments were loaded
     */
    public int loadAppointments(PatientService patients, DoctorService doctors, AppointmentService appointments) {
        List<String[]> rows = CSVUtil.read(dataDir.resolve("appointments.csv"), APPOINTMENT_HEADER);
        int count = 0;
        for (String[] row : rows) {
            try {
                Patient patient = patients.getById(row[1]);
                Doctor doctor = doctors.getById(row[2]);
                LocalDateTime slot = DateUtil.parseIso(row[3]);
                Appointment appointment = new Appointment(row[0], patient, doctor, slot, row[5]);
                AppointmentStatus status = AppointmentStatus.valueOf(row[4]);
                if (status == AppointmentStatus.CONFIRMED) {
                    appointment.changeStatus(AppointmentStatus.CONFIRMED);
                } else if (status == AppointmentStatus.COMPLETED) {
                    appointment.changeStatus(AppointmentStatus.CONFIRMED);
                    appointment.changeStatus(AppointmentStatus.COMPLETED);
                } else if (status == AppointmentStatus.NO_SHOW) {
                    appointment.changeStatus(AppointmentStatus.CONFIRMED);
                    appointment.changeStatus(AppointmentStatus.NO_SHOW);
                } else if (status == AppointmentStatus.CANCELLED) {
                    appointment.changeStatus(AppointmentStatus.CANCELLED);
                }
                for (String note : CSVUtil.splitList(row[6])) {
                    appointment.addNote(note);
                }
                appointments.add(appointment);
                IdGenerator.eager().ensureAbove(EntityType.APPOINTMENT, suffixOf(row[0]));
                count++;
            } catch (RuntimeException ex) {
                throw new PersistenceException("Bad appointment row: " + String.join(",", row), ex);
            }
        }
        return count;
    }

    // -------------------------------------------------------- serialization

    /**
     * Writes the whole clinic as one Java serialization snapshot.
     *
     * @param patients     registry to snapshot
     * @param doctors      registry to snapshot
     * @param appointments registry to snapshot
     */
    public void saveSnapshot(PatientService patients, DoctorService doctors, AppointmentService appointments) {
        ClinicSnapshot snapshot = new ClinicSnapshot(patients.all(), doctors.all(), appointments.all());
        Path target = dataDir.resolve("clinic.ser");
        try {
            Files.createDirectories(dataDir);
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(target)))) {
                out.writeObject(snapshot);
            }
        } catch (IOException ex) {
            throw new PersistenceException("Could not write snapshot " + target, ex);
        }
    }

    /**
     * Restores the clinic from the serialization snapshot, replacing what is in memory.
     *
     * @param patients     registry that receives the patients
     * @param doctors      registry that receives the doctors
     * @param appointments registry that receives the appointments
     * @return how many records were restored
     */
    public int loadSnapshot(PatientService patients, DoctorService doctors, AppointmentService appointments) {
        Path source = dataDir.resolve("clinic.ser");
        if (!Files.exists(source)) {
            return 0;
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(source)))) {
            ClinicSnapshot snapshot = (ClinicSnapshot) in.readObject();
            snapshot.patients.forEach(patients::add);
            snapshot.doctors.forEach(doctors::add);
            snapshot.appointments.forEach(appointments::add);
            return snapshot.patients.size() + snapshot.doctors.size() + snapshot.appointments.size();
        } catch (IOException | ClassNotFoundException ex) {
            throw new PersistenceException("Could not read snapshot " + source, ex);
        }
    }

    private static int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidDataException("Could not parse " + field + " from '" + value + "'", ex, field);
        }
    }

    private static double parseDouble(String value, String field) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidDataException("Could not parse " + field + " from '" + value + "'", ex, field);
        }
    }

    private static int suffixOf(String id) {
        int dash = id.lastIndexOf('-');
        if (dash < 0 || dash == id.length() - 1) {
            return 1000;
        }
        try {
            return Integer.parseInt(id.substring(dash + 1));
        } catch (NumberFormatException ex) {
            return 1000;
        }
    }

    /** Serializable snapshot used by the Java serialization bonus. */
    public static class ClinicSnapshot implements Serializable {

        private static final long serialVersionUID = 1L;

        /** The patients in the snapshot. */
        private final List<Patient> patients;
        /** The doctors in the snapshot. */
        private final List<Doctor> doctors;
        /** The appointments in the snapshot. */
        private final List<Appointment> appointments;

        /**
         * Copies the clinic into one serializable object.
         *
         * @param patients     the patients to include
         * @param doctors      the doctors to include
         * @param appointments the appointments to include
         */
        public ClinicSnapshot(List<Patient> patients, List<Doctor> doctors, List<Appointment> appointments) {
            this.patients = new ArrayList<>(patients);
            this.doctors = new ArrayList<>(doctors);
            this.appointments = new ArrayList<>(appointments);
        }
    }
}
