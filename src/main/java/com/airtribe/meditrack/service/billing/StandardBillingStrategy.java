package com.airtribe.meditrack.service.billing;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;

/** Doctor fee plus tax, paid entirely by the patient. */
public class StandardBillingStrategy implements BillingStrategy {

    @Override
    public String getName() {
        return "STANDARD";
    }

    @Override
    public Bill generateBill(Appointment appointment) {
        double base = appointment.getDoctor().getConsultationFee();
        double tax = base * Constants.DEFAULT_TAX_RATE;
        return BillFactory.consultationBill(appointment, base, tax);
    }

    @Override
    public Bill generateBillForDoctor(Doctor doctor) {
        double base = doctor.getConsultationFee();
        double tax = base * Constants.DEFAULT_TAX_RATE;
        return BillFactory.walkInBill(doctor, base, tax);
    }
}
