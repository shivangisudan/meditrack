package com.airtribe.meditrack.entity;

/** A bill with a concession applied, for example the senior citizen discount. */
public class DiscountedBill extends Bill {

    private static final long serialVersionUID = 1L;

    /** Why the concession was given, e.g. senior citizen. */
    private final String discountReason;

    /**
     * Creates a bill with a concession applied.
     *
     * @param billId         the bill id
     * @param appointmentId  the appointment being billed
     * @param patientName    patient name printed on the bill
     * @param baseAmount     the doctor fee
     * @param taxAmount      the tax on the fee
     * @param discountAmount the concession taken off
     * @param discountReason why the concession was given
     */
    public DiscountedBill(String billId, String appointmentId, String patientName,
                          double baseAmount, double taxAmount, double discountAmount, String discountReason) {
        super(billId, appointmentId, patientName, baseAmount, taxAmount, discountAmount);
        this.discountReason = discountReason == null ? "" : discountReason;
    }

    /** @return why the concession was given */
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
