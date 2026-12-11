package com.airtribe.meditrack.entity;

/** A plain self-paying consultation bill: doctor fee plus tax. */
public class ConsultationBill extends Bill {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a consultation bill with no discount.
     *
     * @param billId        the bill id
     * @param appointmentId the appointment being billed
     * @param patientName   patient name printed on the bill
     * @param baseAmount    the doctor fee
     * @param taxAmount     the tax on the fee
     */
    public ConsultationBill(String billId, String appointmentId, String patientName,
                            double baseAmount, double taxAmount) {
        super(billId, appointmentId, patientName, baseAmount, taxAmount, 0.0);
    }

    @Override
    public String getBillType() {
        return "CONSULTATION";
    }
}
