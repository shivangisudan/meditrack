package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.Validator;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Shared state and behaviour of every human in the clinic: doctors and patients.
 *
 * <p>All fields are private and every write goes through a setter that validates
 * with {@link Validator}, so an invalid person can never exist in memory.</p>
 */
public abstract class Person extends MedicalEntity {

    private static final long serialVersionUID = 1L;

    /** Full name. */
    private String name;
    /** Age in years. */
    private int age;
    /** MALE, FEMALE or OTHER. */
    private String gender;
    /** Contact number. */
    private String phone;
    /** Contact email. */
    private String email;

    /**
     * Creates a person and validates every field through {@link Validator}.
     *
     * @param id     the entity id
     * @param name   full name
     * @param age    age in years
     * @param gender MALE, FEMALE or OTHER
     * @param phone  contact number
     * @param email  contact email
     */
    protected Person(String id, String name, int age, String gender, String phone, String email) {
        this(id, LocalDateTime.now(), name, age, gender, phone, email);
    }

    /**
     * Creates a person with an explicit creation time, used when restoring saved data.
     *
     * @param id        the entity id
     * @param createdAt when the record was first created
     * @param name      full name
     * @param age       age in years
     * @param gender    MALE, FEMALE or OTHER
     * @param phone     contact number
     * @param email     contact email
     */
    protected Person(String id, LocalDateTime createdAt, String name, int age,
                     String gender, String phone, String email) {
        super(id, createdAt);
        this.name = Validator.validateName(name);
        this.age = Validator.validateAge(age);
        this.gender = Validator.validateGender(gender);
        this.phone = Validator.validatePhone(phone);
        this.email = Validator.validateEmail(email);
    }

    /**
     * Copy constructor used by subclasses that implement {@link Cloneable}.
     *
     * @param other the person to copy
     */
    protected Person(Person other) {
        this(other.getId(), other.getCreatedAt(), other.name, other.age,
                other.gender, other.phone, other.email);
    }

    /** @return the full name */
    public String getName() {
        return name;
    }

    /** @param name the full name, validated before it is stored */
    public void setName(String name) {
        this.name = Validator.validateName(name);
    }

    /** @return the age in years */
    public int getAge() {
        return age;
    }

    /** @param age the age in years, validated before it is stored */
    public void setAge(int age) {
        this.age = Validator.validateAge(age);
    }

    /** @return MALE, FEMALE or OTHER */
    public String getGender() {
        return gender;
    }

    /** @param gender MALE, FEMALE or OTHER, in any case */
    public void setGender(String gender) {
        this.gender = Validator.validateGender(gender);
    }

    /** @return the contact number */
    public String getPhone() {
        return phone;
    }

    /** @param phone the contact number, validated before it is stored */
    public void setPhone(String phone) {
        this.phone = Validator.validatePhone(phone);
    }

    /** @return the contact email */
    public String getEmail() {
        return email;
    }

    /** @param email the contact email, validated before it is stored */
    public void setEmail(String email) {
        this.email = Validator.validateEmail(email);
    }

    /**
     * Role of this person in the clinic, used by the console views.
     *
     * @return {@code DOCTOR} or {@code PATIENT}
     */
    public abstract String getRole();

    @Override
    public String getSummary() {
        return String.format("%s %s (%s, %d yrs, %s)", getRole(), name, getId(), age, gender);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Person person = (Person) o;
        return Objects.equals(name, person.name) && Objects.equals(phone, person.phone);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, phone);
    }
}
