package com.portfolio.petclinic.utils;

/**
 * One row of a data-driven test: put this value in this field and expect this result.
 * TestNG prints toString() in the report, so every row has a readable name.
 */
public record FieldCase(String field, String value, String expected, String reason) {

    @Override
    public String toString() {
        // A 256-character value would make the report unreadable, so only its length is shown.
        String shownValue = value.length() > 20 ? value.length() + " characters" : "'" + value + "'";
        return field + " = " + shownValue + " -> " + expected + " (" + reason + ")";
    }
}
