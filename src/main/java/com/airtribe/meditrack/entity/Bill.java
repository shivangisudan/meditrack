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

    /** The bill's own id. */
    private final String billId;
    /** The appointment being billed, empty for a walk-in. */
    private final String appointmentId;
    /** Patient name printed on the bill. */
    private final String patientName;
    /** Fee before tax and discount. */
    private final double baseAmount;
    /** Tax added to the fee. */
    private final double taxAmount;
    /** Discount taken off the fee. */
    private final double discountAmount;
    /** When the bill was issued. */
    private final LocalDateTime issuedAt;

    /**
     * Creates a bill. The money fields are rounded to paise on the way in, so a bill
     * never carries a fraction of a paisa.
     *
     * @param billId        the bill's own id
     * @param appointmentId the appointment being billed, empty for a walk-in
     * @param patientName   name printed on the bill
     * @param baseAmount    fee before tax and discount
     * @param taxAmount     tax added
     * @param discountAmount discount taken off
     */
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

    /**
     * Rounds an amount to paise. The long from {@code Math.round} is widened back to a
     * double, which is the widening cast shown in the demo.
     *
     * @param value the raw amount
     * @return the amount rounded to two decimals
     */
    protected static double round(double value) {
        return (double) Math.round(value * 100.0) / 100.0;  // Math.round gives a long, widened back to double
    }

    /**
     * Concrete bill type name, e.g. CONSULTATION, INSURANCE or DISCOUNTED.
     *
     * @return the bill type label
     */
    public abstract String getBillType();

    /** @return the bill's own id */
    public String getBillId() {
        return billId;
    }

    /** @return the appointment being billed, or an empty string for a walk-in */
    public String getAppointmentId() {
        return appointmentId;
    }

    /** @return the patient name printed on the bill */
    public String getPatientName() {
        return patientName;
    }

    /** @return the fee before tax and discount */
    public double getBaseAmount() {
        return baseAmount;
    }

    /** @return the tax added to the fee */
    public double getTaxAmount() {
        return taxAmount;
    }

    /** @return the discount taken off the fee */
    public double getDiscountAmount() {
        return discountAmount;
    }

    /** @return when the bill was issued */
    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /**
     * base + tax - discount, rounded to paise.
     *
     * @return the total before any insurance or senior citizen adjustment
     */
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

    /**
     * Immutable snapshot of this bill, safe to hand to reporting code.
     *
     * @return a {@link BillSummary} built from this bill
     */
    public BillSummary toSummary() {
        return BillSummary.of(this);
    }

    @Override
    public String toString() {
        return String.format("%s[billId=%s, appointment=%s, base=%.2f, tax=%.2f, discount=%.2f, total=%.2f]",
                getBillType(), billId, appointmentId, baseAmount, taxAmount, discountAmount, getTotalAmount());
    }
}
