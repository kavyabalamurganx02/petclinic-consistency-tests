package com.portfolio.petclinic.models;

/**
 * A pet as the three layers see it. A record compares all its values with equals().
 * The birth date is text like 2020-05-17, the form the API and the database use.
 */
public record Pet(String name, String birthDate, String type) {
}
