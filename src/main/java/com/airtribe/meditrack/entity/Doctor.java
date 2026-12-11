package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.interfaces.Billable;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.service.billing.BillingStrategy;
import com.airtribe.meditrack.util.Validator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A doctor working at the clinic.
 *
 * <p>Inherits identity and contact details from {@link Person}, adds the
 * specialisation (an enum), the consultation fee and availability. A doctor is
 * {@link Payable} (the fee is what a consultation costs) and {@link Billable}
 * (a walk-in consultation can be billed without an appointment record).</p>
 */
public class Doctor extends Person implements Payable, Billable, Cloneable, Serializable {

    private static final long serialVersionUID = 1L;

    /** The doctor's department. */
    private Specialization specialization;
    /** What a consultation costs. */
    private double consultationFee;
    /** Years in practice. */
    private int yearsOfExperience;
    /** Whether the doctor is taking appointments. */
    private boolean available;

    /**
     * Creates a doctor. Every person field is validated and the fee must be positive.
     *
     * @param id             the doctor id
     * @param name           full name
     * @param age            age in years
     * @param gender         MALE, FEMALE or OTHER
     * @param phone          contact number
     * @param email          contact email
     * @param specialization the department
     * @param consultationFee consultation fee
     * @param yearsOfExperience years of experience
     */
    public Doctor(String id, String name, int age, String gender, String phone, String email,
                  Specialization specialization, double consultationFee, int yearsOfExperience) {
        super(id, name, age, gender, phone, email);
        this.specialization = Validator.requireNonNull(specialization, "specialization");
        this.consultationFee = Validator.validateFee(consultationFee);
        this.yearsOfExperience = Validator.validateExperience(yearsOfExperience);
        this.available = true;
    }

    private Doctor(String id, LocalDateTime createdAt, String name, int age, String gender,
                   String phone, String email, Specialization specialization, double consultationFee,
                   int yearsOfExperience, boolean available) {
        super(id, createdAt, name, age, gender, phone, email);
        this.specialization = specialization;
        this.consultationFee = consultationFee;
        this.yearsOfExperience = yearsOfExperience;
        this.available = available;
    }

    /** Copy constructor used by {@link #clone()}. */
    /**
     * Copy constructor used by {@link #clone()}.
     *
     * @param other the doctor to copy
     */
    public Doctor(Doctor other) {
        this(other.getId(), other.getCreatedAt(), other.getName(), other.getAge(), other.getGender(),
                other.getPhone(), other.getEmail(), other.specialization, other.consultationFee,
                other.yearsOfExperience, other.available);
    }

    @Override
    public Doctor clone() {
        return new Doctor(this);
    }

    /** @return the doctor's department */
    public Specialization getSpecialization() {
        return specialization;
    }

    /** @param specialization the doctor's department */
    public void setSpecialization(Specialization specialization) {
        this.specialization = Validator.requireNonNull(specialization, "specialization");
    }

    /** @return what a consultation costs */
    public double getConsultationFee() {
        return consultationFee;
    }

    /** @param consultationFee the new fee, validated before it is stored */
    public void setConsultationFee(double consultationFee) {
        this.consultationFee = Validator.validateFee(consultationFee);
    }

    /** @return years in practice */
    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    /** @param yearsOfExperience years in practice, validated before it is stored */
    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = Validator.validateExperience(yearsOfExperience);
    }

    /** @return whether the doctor is taking appointments */
    public boolean isAvailable() {
        return available;
    }

    /** @param available whether the doctor is taking appointments */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String getRole() {
        return "DOCTOR";
    }

    @Override
    public double getPayableAmount() {
        return consultationFee;
    }

    @Override
    public String getPaymentDescription() {
        return "Consultation fee for Dr. " + getName() + " (" + specialization.getLabel() + ")";
    }

    /** Billing a walk-in consultation: the strategy decides the amount, the factory builds the bill. */
    @Override
    public Bill generateBill(BillingStrategy strategy) {
        return Validator.requireNonNull(strategy, "billingStrategy").generateBillForDoctor(this);
    }

    @Override
    public String getSummary() {
        return String.format("Dr. %s (%s) - %s, fee %.2f, %d yrs exp%s",
                getName(), getId(), specialization.getLabel(), consultationFee, yearsOfExperience,
                available ? "" : ", ON LEAVE");
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Doctor doctor = (Doctor) o;
        return specialization == doctor.specialization
                && Double.compare(doctor.consultationFee, consultationFee) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), specialization, consultationFee);
    }

    /** Fee with the configured tax applied, handy for console views. */
    /**
     * The consultation fee with tax added, through the default method on {@link Payable}.
     *
     * @return the fee including tax
     */
    public double feeWithTax() {
        return consultationFee * (1 + Constants.DEFAULT_TAX_RATE);
    }
}
