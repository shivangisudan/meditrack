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

    /**
     * Prices this item with the given strategy.
     *
     * @param strategy the pricing rule to apply, for example standard, insurance or
     *                 senior citizen
     * @return the bill for this item
     */
    Bill generateBill(BillingStrategy strategy);
}
