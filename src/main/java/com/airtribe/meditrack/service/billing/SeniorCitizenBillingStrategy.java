package com.airtribe.meditrack.service.billing;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Person;

/** Applies the senior citizen concession to the consultation fee. */
public class SeniorCitizenBillingStrategy implements BillingStrategy {

    @Override
    public String getName() {
        return "SENIOR_CITIZEN";
    }

    @Override
    public Bill generateBill(Appointment appointment) {
        double base = appointment.getDoctor().getConsultationFee();
        return build(appointment, appointment.getPatient(), base);
    }

    @Override
    public Bill generateBillForDoctor(Doctor doctor) {
        double base = doctor.getConsultationFee();
        return BillFactory.discountedWalkInBill(doctor, base, base * Constants.DEFAULT_TAX_RATE,
                0.0, "no patient on walk-in");
    }

    private Bill build(Appointment appointment, Person patient, double base) {
        double tax = base * Constants.DEFAULT_TAX_RATE;
        double discount = patient.getAge() >= Constants.SENIOR_CITIZEN_AGE
                ? base * Constants.SENIOR_CITIZEN_DISCOUNT_RATE
                : 0.0;
        String reason = discount > 0 ? "senior citizen concession" : "no concession applicable";
        return BillFactory.discountedBill(appointment, base, tax, discount, reason);
    }
}
