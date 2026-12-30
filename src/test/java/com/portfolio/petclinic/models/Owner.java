package com.portfolio.petclinic.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * An owner as the three layers see it. The same class is used for the UI,
 * the API and the database, so they can be compared field by field.
 */
@JsonIgnoreProperties(ignoreUnknown = true)   // the API also sends "pets", which we do not model
@JsonInclude(JsonInclude.Include.NON_NULL)    // do not send "id": null when creating an owner
public class Owner {

    private Integer id;          // assigned by the database; null before the owner is saved
    private String firstName;
    private String lastName;
    private String address;
    private String city;
    private String telephone;

    public Owner() {
        // Needed later so JSON can be turned into an Owner.
    }

    public Owner(String firstName, String lastName, String address, String city, String telephone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.city = city;
        this.telephone = telephone;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    @Override
    public String toString() {
        return "Owner{id=" + id + ", firstName='" + firstName + "', lastName='" + lastName
                + "', address='" + address + "', city='" + city + "', telephone='" + telephone + "'}";
    }
}