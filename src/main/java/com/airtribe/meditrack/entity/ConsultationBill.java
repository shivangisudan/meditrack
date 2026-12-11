package com.airtribe.meditrack.entity;

/** A plain self-paying consultation bill: doctor fee plus tax. */
public class ConsultationBill extends Bill {

    private static final long serialVersionUID = 1L;

    public ConsultationBill(String billId, String appointmentId, String patientName,
                            double baseAmount, double taxAmount) {
        super(billId, appointmentId, patientName, baseAmount, taxAmount, 0.0);
    }

    @Override
    public String getBillType() {
        return "CONSULTATION";
    }
}
