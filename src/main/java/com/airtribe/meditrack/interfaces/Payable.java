package com.airtribe.meditrack.interfaces;

/**
 * Something a patient can be charged for.
 *
 * <p>{@link #amountWithTax(double)} is a default method: every payable item gets
 * tax handling for free, and a subtype can still override it.</p>
 */
public interface Payable {

    double getPayableAmount();

    String getPaymentDescription();

    default double amountWithTax(double taxRate) {
        if (taxRate < 0) {
            throw new IllegalArgumentException("Tax rate must not be negative: " + taxRate);
        }
        return Math.round(getPayableAmount() * (1 + taxRate) * 100.0) / 100.0;
    }
}
