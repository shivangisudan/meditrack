package com.airtribe.meditrack.interfaces;

/**
 * Something a patient can be charged for.
 *
 * <p>{@link #amountWithTax(double)} is a default method: every payable item gets
 * tax handling for free, and a subtype can still override it.</p>
 */
public interface Payable {

    /**
     * The amount the patient actually owes for this item, before tax.
     *
     * @return the payable amount in rupees
     */
    double getPayableAmount();

    /**
     * Short text describing what is being paid for.
     *
     * @return the description printed on the bill
     */
    String getPaymentDescription();

    /**
     * Adds tax to the payable amount, rounded to paise. This is the default method that
     * every payable item inherits.
     *
     * @param taxRate the tax rate, e.g. 0.18 for 18 percent
     * @return the amount including tax
     */
    default double amountWithTax(double taxRate) {
        if (taxRate < 0) {
            throw new IllegalArgumentException("Tax rate must not be negative: " + taxRate);
        }
        return Math.round(getPayableAmount() * (1 + taxRate) * 100.0) / 100.0;
    }
}
