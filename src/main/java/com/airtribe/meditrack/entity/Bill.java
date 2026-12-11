package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Payable;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Base class of every bill the clinic issues.
 *
 * <p>The concrete bill types override {@link #getBillType()} and
 * {@link #getPayableAmount()}, which is where polymorphism shows up: a list of
 * bills can be totalled without knowing which subtype each element is.</p>
 */
public abstract class Bill implements Payable, Serializable {

    private static final long serialVersionUID = 1L;

    private final String billId;
    private final String appointmentId;
    private final String patientName;
    private final double baseAmount;
    private final double taxAmount;
    private final double discountAmount;
    private final LocalDateTime issuedAt;

    protected Bill(String billId, String appointmentId, String patientName,
                   double baseAmount, double taxAmount, double discountAmount) {
        this.billId = Objects.requireNonNull(billId, "billId");
        this.appointmentId = appointmentId == null ? "" : appointmentId;
        this.patientName = patientName == null ? "" : patientName;
        this.baseAmount = round(baseAmount);
        this.taxAmount = round(taxAmount);
        this.discountAmount = round(discountAmount);
        this.issuedAt = LocalDateTime.now();
    }

    protected static double round(double value) {
        return (double) Math.round(value * 100.0) / 100.0;  // Math.round gives a long, widened back to double
    }

    /** Concrete bill type name, e.g. CONSULTATION, INSURANCE or DISCOUNTED. */
    public abstract String getBillType();

    public String getBillId() {
        return billId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientName() {
        return patientName;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /** base + tax - discount, rounded to paise. */
    public double getTotalAmount() {
        return round(baseAmount + taxAmount - discountAmount);
    }

    @Override
    public double getPayableAmount() {
        return getTotalAmount();
    }

    @Override
    public String getPaymentDescription() {
        return getBillType() + " bill " + billId + " for " + patientName;
    }

    /** Immutable snapshot of this bill, safe to hand to reporting code. */
    public BillSummary toSummary() {
        return BillSummary.of(this);
    }

    @Override
    public String toString() {
        return String.format("%s[billId=%s, appointment=%s, base=%.2f, tax=%.2f, discount=%.2f, total=%.2f]",
                getBillType(), billId, appointmentId, baseAmount, taxAmount, discountAmount, getTotalAmount());
    }
}
