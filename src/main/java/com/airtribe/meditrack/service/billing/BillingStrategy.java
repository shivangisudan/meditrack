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

    String getName();

    Bill generateBill(Appointment appointment);

    /** Billing a walk-in consultation that has no appointment record yet. */
    Bill generateBillForDoctor(Doctor doctor);
}
