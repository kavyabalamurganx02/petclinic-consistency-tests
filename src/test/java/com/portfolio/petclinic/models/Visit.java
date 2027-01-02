package com.portfolio.petclinic.models;

/**
 * A visit to the vet as the three layers see it. The date is text like 2026-11-03.
 */
public record Visit(String date, String description) {
}
