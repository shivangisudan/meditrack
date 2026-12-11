package com.airtribe.meditrack.service.billing;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.Doctor;

/**
 * Strategy pattern: how a visit is priced.
 *
 * <p>The appointment does not know which rules apply; it delegates to the
 * strategy it is given, so new pricing rules can be added without touching the
 * entities.</p>
 */
public interface BillingStrategy {

    /** @return the name of the rule, shown in the console */
    String getName();

    /**
     * Prices a booked visit.
     *
     * @param appointment the visit to price
     * @return the bill for that visit
     */
    Bill generateBill(Appointment appointment);

    /**
     * Prices a walk-in consultation that has no appointment record yet.
     *
     * @param doctor the doctor who saw the patient
     * @return the bill for that consultation
     */
    Bill generateBillForDoctor(Doctor doctor);
}
