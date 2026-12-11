package com.airtribe.meditrack.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Mutable postal address used by {@link Patient}.
 *
 * <p>It exists as a separate object on purpose: it is the nested mutable object
 * used to demonstrate deep vs shallow cloning in {@link Patient#clone()}.</p>
 */
public class Address implements Serializable {

    private static final long serialVersionUID = 1L;

    private String line1;
    private String city;
    private String state;
    private String pincode;

    public Address(String line1, String city, String state, String pincode) {
        this.line1 = line1 == null ? "" : line1.trim();
        this.city = city == null ? "" : city.trim();
        this.state = state == null ? "" : state.trim();
        this.pincode = pincode == null ? "" : pincode.trim();
    }

    /** Copy constructor: creates an independent address object. */
    public Address(Address other) {
        this(other.line1, other.city, other.state, other.pincode);
    }

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1 == null ? "" : line1.trim();
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city == null ? "" : city.trim();
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state == null ? "" : state.trim();
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode == null ? "" : pincode.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Address)) {
            return false;
        }
        Address address = (Address) o;
        return line1.equals(address.line1)
                && city.equals(address.city)
                && state.equals(address.state)
                && pincode.equals(address.pincode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(line1, city, state, pincode);
    }

    @Override
    public String toString() {
        return String.join(", ", line1, city, state, pincode);
    }
}
