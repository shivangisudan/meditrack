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

    /**
     * Doctors in one specialisation, sorted by name.
     *
     * @param doctors        every doctor in the clinic
     * @param specialization the specialisation to keep
     * @return the matching doctors, sorted by name
     */
    public List<Doctor> doctorsBySpecialization(List<Doctor> doctors, Specialization specialization) {
        return doctors.stream()
                .filter(doctor -> doctor.getSpecialization() == specialization)
                .sorted(Comparator.comparing(Doctor::getName))
                .collect(Collectors.toList());
    }

    /**
     * Mean consultation fee across the given doctors.
     *
     * @param doctors the doctors to average
     * @return the average, or an empty {@link OptionalDouble} when the list is empty
     */
    public OptionalDouble averageConsultationFee(List<Doctor> doctors) {
        return doctors.stream().mapToDouble(Doctor::getConsultationFee).average();
    }

    /**
     * Appointment count per doctor name, busiest first.
     *
     * @param appointments every appointment in the clinic
     * @return doctor name to count, ordered by count descending
     */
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

    /**
     * Money billed per specialisation, counting completed visits only.
     *
     * @param appointments every appointment in the clinic
     * @param strategy     the pricing rule used to price each visit
     * @return specialisation label to total payable amount
     */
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
     *
     * @param appointments every appointment in the clinic
     * @param limit        how many patients to return, at most
     * @return "name (n visits)" lines, busiest first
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

    /**
     * Appointment count per calendar month.
     *
     * @param appointments every appointment in the clinic
     * @return month to count, oldest month first
     */
    public Map<YearMonth, Long> appointmentsByMonth(List<Appointment> appointments) {
        return appointments.stream()
                .collect(Collectors.groupingBy(
                        appointment -> YearMonth.from(appointment.getSlot()),
                        java.util.TreeMap::new,
                        Collectors.counting()));
    }

    /**
     * Total money billed for completed visits.
     *
     * @param appointments every appointment in the clinic
     * @param strategy     the pricing rule used to price each visit
     * @return the sum of the payable amounts
     */
    public double totalBilled(List<Appointment> appointments, BillingStrategy strategy) {
        return appointments.stream()
                .filter(appointment -> appointment.getStatus() == AppointmentStatus.COMPLETED)
                .mapToDouble(appointment -> appointment.generateBill(strategy).getPayableAmount())
                .sum();
    }
}
