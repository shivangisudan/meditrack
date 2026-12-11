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

    public static Bill consultationBill(Appointment appointment, double base, double tax) {
        return new ConsultationBill(nextBillId(), appointment.getId(), appointment.getPatient().getName(), base, tax);
    }

    public static Bill walkInBill(Doctor doctor, double base, double tax) {
        return new ConsultationBill(nextBillId(), "WALK-IN", "walk-in patient", base, tax);
    }

    public static Bill insuranceBill(Appointment appointment, double base, double tax,
                                     String insurer, double coverageRate) {
        return new InsuranceBill(nextBillId(), appointment.getId(), appointment.getPatient().getName(),
                base, tax, insurer, coverageRate);
    }

    public static Bill insuranceWalkInBill(Doctor doctor, double base, double tax,
                                           String insurer, double coverageRate) {
        return new InsuranceBill(nextBillId(), "WALK-IN", "walk-in patient", base, tax, insurer, coverageRate);
    }

    public static Bill discountedBill(Appointment appointment, double base, double tax,
                                      double discount, String reason) {
        return new DiscountedBill(nextBillId(), appointment.getId(), appointment.getPatient().getName(),
                base, tax, discount, reason);
    }

    public static Bill discountedWalkInBill(Doctor doctor, double base, double tax,
                                            double discount, String reason) {
        return new DiscountedBill(nextBillId(), "WALK-IN", "walk-in patient", base, tax, discount, reason);
    }
}
