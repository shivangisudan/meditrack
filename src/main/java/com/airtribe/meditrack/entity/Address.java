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

    /** House or flat and street. */
    private String line1;
    /** City name. */
    private String city;
    /** State name. */
    private String state;
    /** Postal code. */
    private String pincode;

    /**
     * Creates an address. Null parts become empty strings and every part is trimmed,
     * so an address printed back to the user never has stray spaces.
     *
     * @param line1   house or flat and street
     * @param city    city name
     * @param state   state name
     * @param pincode postal code
     */
    public Address(String line1, String city, String state, String pincode) {
        this.line1 = line1 == null ? "" : line1.trim();
        this.city = city == null ? "" : city.trim();
        this.state = state == null ? "" : state.trim();
        this.pincode = pincode == null ? "" : pincode.trim();
    }

    /**
     * Copy constructor: creates an independent address object, which is what makes
     * {@link Patient#clone()} a deep copy.
     *
     * @param other the address to copy
     */
    public Address(Address other) {
        this(other.line1, other.city, other.state, other.pincode);
    }

    /** @return the house or flat and street line */
    public String getLine1() {
        return line1;
    }

    /** @param line1 the house or flat and street line, trimmed */
    public void setLine1(String line1) {
        this.line1 = line1 == null ? "" : line1.trim();
    }

    /** @return the city */
    public String getCity() {
        return city;
    }

    /** @param city the city, trimmed */
    public void setCity(String city) {
        this.city = city == null ? "" : city.trim();
    }

    /** @return the state */
    public String getState() {
        return state;
    }

    /** @param state the state, trimmed */
    public void setState(String state) {
        this.state = state == null ? "" : state.trim();
    }

    /** @return the postal code */
    public String getPincode() {
        return pincode;
    }

    /** @param pincode the postal code, trimmed */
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
