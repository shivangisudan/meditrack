package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Rule-based assistant: recommends a specialisation from the symptoms a patient
 * describes and suggests the next free appointment slots.
 *
 * <p>No external service is called - the rules are a keyword table, which keeps
 * the feature deterministic and testable.</p>
 */
public class AIHelper {

    private static final Map<Specialization, List<String>> SYMPTOM_RULES = new LinkedHashMap<>();

    static {
        SYMPTOM_RULES.put(Specialization.CARDIOLOGY,
                List.of("chest pain", "palpitation", "breathless", "heart", "blood pressure"));
        SYMPTOM_RULES.put(Specialization.DERMATOLOGY,
                List.of("rash", "skin", "acne", "itch", "hair fall"));
        SYMPTOM_RULES.put(Specialization.ORTHOPAEDICS,
                List.of("joint", "knee", "fracture", "back pain", "sprain"));
        SYMPTOM_RULES.put(Specialization.PAEDIATRICS,
                List.of("child", "infant", "baby", "vaccination"));
        SYMPTOM_RULES.put(Specialization.NEUROLOGY,
                List.of("headache", "migraine", "seizure", "numbness", "memory"));
        SYMPTOM_RULES.put(Specialization.ENT,
                List.of("ear", "nose", "throat", "sinus", "hearing"));
    }

    /**
     * Returns the specialisation that matches the most symptom keywords, falling
     * back to general medicine when nothing matches.
     *
     * @param symptoms what the patient typed, in any case
     * @return the best matching specialisation, never null
     */
    public Specialization recommendSpecialization(String symptoms) {
        if (symptoms == null || symptoms.trim().isEmpty()) {
            return Specialization.GENERAL_MEDICINE;
        }
        String text = symptoms.toLowerCase(Locale.ROOT);
        Specialization best = Specialization.GENERAL_MEDICINE;
        int bestScore = 0;
        for (Map.Entry<Specialization, List<String>> entry : SYMPTOM_RULES.entrySet()) {
            int score = 0;
            for (String keyword : entry.getValue()) {
                if (text.contains(keyword)) {
                    score++;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = entry.getKey();
            }
        }
        return best;
    }

    /**
     * Picks the doctor for a symptom description, preferring the recommended
     * specialisation.
     *
     * @param doctors  the doctors to choose from
     * @param symptoms what the patient typed, in any case
     * @return the first available doctor in the recommended specialisation, else the
     *         first available general medicine doctor, else null when nobody is free
     */
    public Doctor recommendDoctor(List<Doctor> doctors, String symptoms) {
        Specialization recommended = recommendSpecialization(symptoms);
        Doctor fallback = null;
        for (Doctor doctor : doctors) {
            if (!doctor.isAvailable()) {
                continue;
            }
            if (doctor.getSpecialization() == recommended) {
                return doctor;
            }
            if (fallback == null || doctor.getSpecialization() == Specialization.GENERAL_MEDICINE) {
                fallback = doctor;
            }
        }
        return fallback;
    }

    /**
     * Suggests the next free slots for a doctor, skipping slots that are already
     * booked and slots outside clinic hours.
     *
     * @param doctor   the doctor whose calendar is being read
     * @param existing every appointment in the clinic, booked slots are skipped
     * @param from     the earliest time the patient would accept
     * @param count    how many suggestions to return
     * @return the free slots, earliest first
     */
    public List<LocalDateTime> suggestSlots(Doctor doctor, List<Appointment> existing, LocalDateTime from, int count) {
        List<LocalDateTime> suggestions = new ArrayList<>();
        LocalDateTime candidate = DateUtil.roundUpToSlot(from.isBefore(LocalDateTime.now())
                ? LocalDateTime.now() : from);
        int guard = 0;
        while (suggestions.size() < count && guard < 500) {
            guard++;
            if (DateUtil.isWithinClinicHours(candidate) && isFree(doctor, existing, candidate)) {
                suggestions.add(candidate);
            }
            candidate = candidate.plusMinutes(30);
        }
        return suggestions;
    }

    private boolean isFree(Doctor doctor, List<Appointment> existing, LocalDateTime slot) {
        for (Appointment appointment : existing) {
            if (appointment.getDoctor().getId().equals(doctor.getId())
                    && appointment.isActive()
                    && appointment.getSlot().equals(slot)) {
                return false;
            }
        }
        return true;
    }
}
