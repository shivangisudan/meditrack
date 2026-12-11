package com.airtribe.meditrack.entity;

/**
 * A bill where an insurer covers part of the total, so the amount the patient
 * actually pays is lower than {@link #getTotalAmount()}. This override is the
 * clearest example of polymorphic billing: callers only see {@code Payable}.
 */
public class InsuranceBill extends Bill {

    private static final long serialVersionUID = 1L;

    /** Name of the insurance company. */
    private final String insurer;
    /** Share of the total the insurer covers, between 0 and 1. */
    private final double coverageRate;

    /**
     * Creates a bill split between the insurer and the patient. The coverage rate is
     * clamped to 0..1 so a bad input cannot make the patient owe a negative amount.
     *
     * @param billId        the bill id
     * @param appointmentId the appointment being billed
     * @param patientName   patient name printed on the bill
     * @param baseAmount    the doctor fee
     * @param taxAmount     the tax on the fee
     * @param insurer       name of the insurance company
     * @param coverageRate  share the insurer covers, between 0 and 1
     */
    public InsuranceBill(String billId, String appointmentId, String patientName,
                         double baseAmount, double taxAmount, String insurer, double coverageRate) {
        super(billId, appointmentId, patientName, baseAmount, taxAmount, 0.0);
        this.insurer = insurer == null ? "" : insurer;
        this.coverageRate = Math.max(0.0, Math.min(1.0, coverageRate));
    }

    /** @return the insurance company name */
    public String getInsurer() {
        return insurer;
    }

    /** @return the share the insurer covers */
    public double getCoverageRate() {
        return coverageRate;
    }

    /**
     * Amount the insurer pays.
     *
     * @return the covered share of the total
     */
    public double getInsurerShare() {
        return round(getTotalAmount() * coverageRate);
    }

    /** The patient only pays the uncovered share. */
    @Override
    public double getPayableAmount() {
        return round(getTotalAmount() - getInsurerShare());
    }

    @Override
    public String getBillType() {
        return "INSURANCE";
    }

    @Override
    public String getPaymentDescription() {
        return String.format("Insurance bill %s for %s (insurer %s covers %.0f%%)",
                getBillId(), getPatientName(), insurer, coverageRate * 100);
    }
}
