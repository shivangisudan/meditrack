package com.airtribe.meditrack.service.billing;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.ConsultationBill;
import com.airtribe.meditrack.entity.DiscountedBill;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.InsuranceBill;
import com.airtribe.meditrack.util.EntityType;
import com.airtribe.meditrack.util.IdGenerator;

/**
 * Factory pattern: the only place that knows how to construct each bill type.
 *
 * <p>Callers ask for the bill they need instead of instantiating subclasses, so a
 * new bill type is added here and nowhere else.</p>
 */
public final class BillFactory {

    private BillFactory() {
        // utility class
    }

    private static String nextBillId() {
        return IdGenerator.eager().nextId(EntityType.BILL);
    }

    /**
     * A plain consultation bill for a booked visit.
     *
     * @param appointment the visit being billed
     * @param base        the doctor fee
     * @param tax         the tax on the fee
     * @return the new bill
     */
    public static Bill consultationBill(Appointment appointment, double base, double tax) {
        return new ConsultationBill(nextBillId(), appointment.getId(), appointment.getPatient().getName(), base, tax);
    }

    /**
     * A plain consultation bill for a walk-in, recorded without an appointment.
     *
     * @param doctor the doctor who saw the patient
     * @param base   the doctor fee
     * @param tax    the tax on the fee
     * @return the new bill
     */
    public static Bill walkInBill(Doctor doctor, double base, double tax) {
        return new ConsultationBill(nextBillId(), "WALK-IN", "walk-in patient", base, tax);
    }

    /**
     * An insured bill for a booked visit, split between insurer and patient.
     *
     * @param appointment  the visit being billed
     * @param base         the doctor fee
     * @param tax          the tax on the fee
     * @param insurer      name of the insurance company
     * @param coverageRate share the insurer covers, between 0 and 1
     * @return the new bill
     */
    public static Bill insuranceBill(Appointment appointment, double base, double tax,
                                     String insurer, double coverageRate) {
        return new InsuranceBill(nextBillId(), appointment.getId(), appointment.getPatient().getName(),
                base, tax, insurer, coverageRate);
    }

    /**
     * An insured bill for a walk-in, recorded without an appointment.
     *
     * @param doctor       the doctor who saw the patient
     * @param base         the doctor fee
     * @param tax          the tax on the fee
     * @param insurer      name of the insurance company
     * @param coverageRate share the insurer covers, between 0 and 1
     * @return the new bill
     */
    public static Bill insuranceWalkInBill(Doctor doctor, double base, double tax,
                                           String insurer, double coverageRate) {
        return new InsuranceBill(nextBillId(), "WALK-IN", "walk-in patient", base, tax, insurer, coverageRate);
    }

    /**
     * A discounted bill for a booked visit.
     *
     * @param appointment the visit being billed
     * @param base        the doctor fee
     * @param tax         the tax on the fee
     * @param discount    the concession taken off
     * @param reason      why the concession was given
     * @return the new bill
     */
    public static Bill discountedBill(Appointment appointment, double base, double tax,
                                      double discount, String reason) {
        return new DiscountedBill(nextBillId(), appointment.getId(), appointment.getPatient().getName(),
                base, tax, discount, reason);
    }

    /**
     * A discounted bill for a walk-in, recorded without an appointment.
     *
     * @param doctor   the doctor who saw the patient
     * @param base     the doctor fee
     * @param tax      the tax on the fee
     * @param discount the concession taken off
     * @param reason   why the concession was given
     * @return the new bill
     */
    public static Bill discountedWalkInBill(Doctor doctor, double base, double tax,
                                            double discount, String reason) {
        return new DiscountedBill(nextBillId(), "WALK-IN", "walk-in patient", base, tax, discount, reason);
    }
}
