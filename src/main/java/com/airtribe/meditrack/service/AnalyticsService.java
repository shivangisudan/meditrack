package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.service.billing.BillingStrategy;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

/**
 * Read-only reporting built on the Java 8 streams API.
 *
 * <p>Everything here is a pure function over the collections it is given, which
 * keeps the reporting logic testable without a database.</p>
 */
public class AnalyticsService {

    public List<Doctor> doctorsBySpecialization(List<Doctor> doctors, Specialization specialization) {
        return doctors.stream()
                .filter(doctor -> doctor.getSpecialization() == specialization)
                .sorted(Comparator.comparing(Doctor::getName))
                .collect(Collectors.toList());
    }

    public OptionalDouble averageConsultationFee(List<Doctor> doctors) {
        return doctors.stream().mapToDouble(Doctor::getConsultationFee).average();
    }

    public Map<String, Long> appointmentsPerDoctor(List<Appointment> appointments) {
        return appointments.stream()
                .collect(Collectors.groupingBy(
                        appointment -> appointment.getDoctor().getName(),
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    public Map<String, Double> revenueBySpecialization(List<Appointment> appointments, BillingStrategy strategy) {
        Map<String, Double> revenue = new LinkedHashMap<>();
        for (Appointment appointment : appointments) {
            if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
                continue;
            }
            Bill bill = appointment.generateBill(strategy);
            String key = appointment.getDoctor().getSpecialization().getLabel();
            revenue.merge(key, bill.getPayableAmount(), Double::sum);
        }
        return revenue;
    }

    /**
     * Patient name to visit count, counted into a plain {@link HashMap} because the
     * order does not matter: the counts are sorted by size immediately afterwards.
     */
    public List<String> busiestPatients(List<Appointment> appointments, int limit) {
        return appointments.stream()
                .collect(Collectors.groupingBy(appointment -> appointment.getPatient().getName(),
                        HashMap::new,
                        Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(Math.max(0, limit))
                .map(entry -> entry.getKey() + " (" + entry.getValue() + " visits)")
                .collect(Collectors.toList());
    }

    public Map<YearMonth, Long> appointmentsByMonth(List<Appointment> appointments) {
        return appointments.stream()
                .collect(Collectors.groupingBy(
                        appointment -> YearMonth.from(appointment.getSlot()),
                        java.util.TreeMap::new,
                        Collectors.counting()));
    }

    public double totalBilled(List<Appointment> appointments, BillingStrategy strategy) {
        return appointments.stream()
                .filter(appointment -> appointment.getStatus() == AppointmentStatus.COMPLETED)
                .mapToDouble(appointment -> appointment.generateBill(strategy).getPayableAmount())
                .sum();
    }
}
