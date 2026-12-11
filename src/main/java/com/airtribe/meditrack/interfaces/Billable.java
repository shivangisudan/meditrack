package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.service.billing.BillingStrategy;

/**
 * Something that can be turned into a bill.
 *
 * <p>Implemented by {@code Appointment} (a full visit) and {@code Doctor}
 * (a walk-in consultation). Both are billed through a
 * {@link BillingStrategy}, but each implementation calls a different strategy
 * method, so the same call site produces different bills - dynamic dispatch in
 * action.</p>
 */
public interface Billable {

    Bill generateBill(BillingStrategy strategy);
}
