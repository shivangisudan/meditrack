package com.airtribe.meditrack.service.billing;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.util.Validator;

/** The insurer covers a share of the visit, the patient pays the rest. */
public class InsuranceBillingStrategy implements BillingStrategy {

    private final String insurer;
    private final double coverageRate;

    /**
     * Creates the rule for one insurer and coverage rate.
     *
     * @param insurer      name of the insurance company
     * @param coverageRate share the insurer covers, between 0 and 1
     */
    public InsuranceBillingStrategy(String insurer, double coverageRate) {
        this.insurer = Validator.requireText(insurer, "insurer");
        this.coverageRate = coverageRate;
    }

    /**
     * Creates the rule with the default coverage rate from {@code Constants}.
     *
     * @param insurer name of the insurance company
     */
    public InsuranceBillingStrategy(String insurer) {
        this(insurer, Constants.INSURANCE_COVERAGE_RATE);
    }

    @Override
    public String getName() {
        return "INSURANCE";
    }

    @Override
    public Bill generateBill(Appointment appointment) {
        double base = appointment.getDoctor().getConsultationFee();
        double tax = base * Constants.DEFAULT_TAX_RATE;
        return BillFactory.insuranceBill(appointment, base, tax, insurer, coverageRate);
    }

    @Override
    public Bill generateBillForDoctor(Doctor doctor) {
        double base = doctor.getConsultationFee();
        double tax = base * Constants.DEFAULT_TAX_RATE;
        return BillFactory.insuranceWalkInBill(doctor, base, tax, insurer, coverageRate);
    }
}
