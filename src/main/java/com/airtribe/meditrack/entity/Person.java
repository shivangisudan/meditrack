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

    private String name;
    private int age;
    private String gender;
    private String phone;
    private String email;

    protected Person(String id, String name, int age, String gender, String phone, String email) {
        this(id, LocalDateTime.now(), name, age, gender, phone, email);
    }

    protected Person(String id, LocalDateTime createdAt, String name, int age,
                     String gender, String phone, String email) {
        super(id, createdAt);
        this.name = Validator.validateName(name);
        this.age = Validator.validateAge(age);
        this.gender = Validator.validateGender(gender);
        this.phone = Validator.validatePhone(phone);
        this.email = Validator.validateEmail(email);
    }

    /** Copy constructor used by subclasses that implement {@link Cloneable}. */
    protected Person(Person other) {
        this(other.getId(), other.getCreatedAt(), other.name, other.age,
                other.gender, other.phone, other.email);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Validator.validateName(name);
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = Validator.validateAge(age);
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = Validator.validateGender(gender);
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = Validator.validatePhone(phone);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Validator.validateEmail(email);
    }

    /** Role of this person in the clinic, used by the console views. */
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
