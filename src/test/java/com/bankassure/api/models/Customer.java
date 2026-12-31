package com.bankassure.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Response body of GET /login/{username}/{password} and GET /customers/{id}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Customer {

    private long id;
    private String firstName;
    private String lastName;
    private Address address;
    private String phoneNumber;
    private String ssn;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    @Override
    public String toString() {
        return "Customer{id=" + id + ", name=" + firstName + " " + lastName + "}";
    }
}
