package com.airtribe.meditrack.entity;

/** A bill with a concession applied, for example the senior citizen discount. */
public class DiscountedBill extends Bill {

    private static final long serialVersionUID = 1L;

    private final String discountReason;

    public DiscountedBill(String billId, String appointmentId, String patientName,
                          double baseAmount, double taxAmount, double discountAmount, String discountReason) {
        super(billId, appointmentId, patientName, baseAmount, taxAmount, discountAmount);
        this.discountReason = discountReason == null ? "" : discountReason;
    }

    public String getDiscountReason() {
        return discountReason;
    }

    @Override
    public String getBillType() {
        return "DISCOUNTED";
    }

    @Override
    public String getPaymentDescription() {
        return String.format("Discounted bill %s for %s (%s, -%.2f)",
                getBillId(), getPatientName(), discountReason, getDiscountAmount());
    }
}
