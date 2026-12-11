package com.airtribe.meditrack.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable summary of a {@link Bill}.
 *
 * <p>Every field is final, there is no setter, the class cannot be subclassed and
 * the line-item list is copied defensively on the way in and exposed unmodifiable
 * on the way out. That makes an instance safely shareable between threads: once
 * built, nothing can change it.</p>
 */
public final class BillSummary {

    private final String billId;
    private final String appointmentId;
    private final String patientName;
    private final String billType;
    private final double baseAmount;
    private final double taxAmount;
    private final double discountAmount;
    private final double totalAmount;
    private final LocalDateTime issuedAt;
    private final List<String> lineItems;

    private BillSummary(Builder builder) {
        this.billId = builder.billId;
        this.appointmentId = builder.appointmentId;
        this.patientName = builder.patientName;
        this.billType = builder.billType;
        this.baseAmount = builder.baseAmount;
        this.taxAmount = builder.taxAmount;
        this.discountAmount = builder.discountAmount;
        this.totalAmount = builder.totalAmount;
        this.issuedAt = builder.issuedAt;
        this.lineItems = Collections.unmodifiableList(new ArrayList<>(builder.lineItems));
    }

    public static BillSummary of(Bill bill) {
        Objects.requireNonNull(bill, "bill must not be null");
        Builder builder = new Builder()
                .billId(bill.getBillId())
                .appointmentId(bill.getAppointmentId())
                .patientName(bill.getPatientName())
                .billType(bill.getBillType())
                .baseAmount(bill.getBaseAmount())
                .taxAmount(bill.getTaxAmount())
                .discountAmount(bill.getDiscountAmount())
                .totalAmount(bill.getTotalAmount())
                .issuedAt(bill.getIssuedAt());
        builder.addLine("Base fee " + bill.getBaseAmount());
        builder.addLine("Tax " + bill.getTaxAmount());
        if (bill.getDiscountAmount() > 0) {
            builder.addLine("Discount -" + bill.getDiscountAmount());
        }
        builder.addLine("Payable " + bill.getPayableAmount());
        return builder.build();
    }

    public String getBillId() {
        return billId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getBillType() {
        return billType;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /** Unmodifiable view; callers cannot change the summary through it. */
    public List<String> getLineItems() {
        return lineItems;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BillSummary)) {
            return false;
        }
        BillSummary that = (BillSummary) o;
        return Double.compare(that.totalAmount, totalAmount) == 0
                && billId.equals(that.billId)
                && billType.equals(that.billType)
                && lineItems.equals(that.lineItems);
    }

    @Override
    public int hashCode() {
        return Objects.hash(billId, billType, totalAmount, lineItems);
    }

    @Override
    public String toString() {
        return String.format("BillSummary[%s %s for %s, total %.2f, items %s]",
                billType, billId, patientName, totalAmount, lineItems);
    }

    /** Builder keeps the constructor private without exposing a mutable object. */
    public static final class Builder {

        private String billId = "";
        private String appointmentId = "";
        private String patientName = "";
        private String billType = "";
        private double baseAmount;
        private double taxAmount;
        private double discountAmount;
        private double totalAmount;
        private LocalDateTime issuedAt = LocalDateTime.now();
        private final List<String> lineItems = new ArrayList<>();

        public Builder billId(String value) {
            this.billId = value;
            return this;
        }

        public Builder appointmentId(String value) {
            this.appointmentId = value;
            return this;
        }

        public Builder patientName(String value) {
            this.patientName = value;
            return this;
        }

        public Builder billType(String value) {
            this.billType = value;
            return this;
        }

        public Builder baseAmount(double value) {
            this.baseAmount = value;
            return this;
        }

        public Builder taxAmount(double value) {
            this.taxAmount = value;
            return this;
        }

        public Builder discountAmount(double value) {
            this.discountAmount = value;
            return this;
        }

        public Builder totalAmount(double value) {
            this.totalAmount = value;
            return this;
        }

        public Builder issuedAt(LocalDateTime value) {
            this.issuedAt = value;
            return this;
        }

        public Builder addLine(String line) {
            this.lineItems.add(line);
            return this;
        }

        public BillSummary build() {
            return new BillSummary(this);
        }
    }
}
