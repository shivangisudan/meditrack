package com.airtribe.meditrack.entity;

/**
 * A bill where an insurer covers part of the total, so the amount the patient
 * actually pays is lower than {@link #getTotalAmount()}. This override is the
 * clearest example of polymorphic billing: callers only see {@code Payable}.
 */
public class InsuranceBill extends Bill {

    private static final long serialVersionUID = 1L;

    private final String insurer;
    private final double coverageRate;

    public InsuranceBill(String billId, String appointmentId, String patientName,
                         double baseAmount, double taxAmount, String insurer, double coverageRate) {
        super(billId, appointmentId, patientName, baseAmount, taxAmount, 0.0);
        this.insurer = insurer == null ? "" : insurer;
        this.coverageRate = Math.max(0.0, Math.min(1.0, coverageRate));
    }

    public String getInsurer() {
        return insurer;
    }

    public double getCoverageRate() {
        return coverageRate;
    }

    /** Amount the insurer pays. */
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
