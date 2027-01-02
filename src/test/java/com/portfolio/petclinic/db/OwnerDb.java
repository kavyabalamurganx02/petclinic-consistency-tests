package com.portfolio.petclinic.db;

import com.portfolio.petclinic.models.Owner;
import com.portfolio.petclinic.models.Pet;
import com.portfolio.petclinic.models.Visit;
import io.qameta.allure.Step;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reads owners, and their pets and visits, straight from the database with SQL.
 * It only reads (SELECT). The app is the only thing that writes data, so a test can
 * never "fix" the data itself and hide a bug.
 */
public class OwnerDb {

    private static final String SELECT_OWNERS =
            "SELECT id, first_name, last_name, address, city, telephone FROM owners";

    /** Reads one owner row by its id. Empty if the table has no such row. */
    @Step("Database: read owner {id}")
    public Optional<Owner> findById(int id) {
        return query(SELECT_OWNERS + " WHERE id = ?", this::toOwner, id).stream().findFirst();
    }

    /** Reads the owner rows whose last name is exactly this text. */
    @Step("Database: find owners by last name \"{lastName}\"")
    public List<Owner> findByLastName(String lastName) {
        return query(SELECT_OWNERS + " WHERE last_name = ? ORDER BY id", this::toOwner, lastName);
    }

    /** Reads the owner rows whose last name starts with this text (letters only, no % or _). */
    @Step("Database: find owners whose last name starts with \"{prefix}\"")
    public List<Owner> findByLastNameStartingWith(String prefix) {
        return query(SELECT_OWNERS + " WHERE last_name LIKE ? ORDER BY id", this::toOwner, prefix + "%");
    }

    /** The pet row holds only the number of its type; the JOIN fetches the name, e.g. "dog". */
    @Step("Database: read the pets of owner {ownerId}")
    public List<Pet> findPets(int ownerId) {
        return query("SELECT pets.name, pets.birth_date, types.name AS type FROM pets"
                        + " JOIN types ON types.id = pets.type_id WHERE pets.owner_id = ? ORDER BY pets.id",
                row -> new Pet(row.getString("name"), row.getString("birth_date"), row.getString("type")),
                ownerId);
    }

    @Step("Database: read the visits of pet {petId}")
    public List<Visit> findVisitsOfPet(int petId) {
        return query("SELECT visit_date, description FROM visits WHERE pet_id = ? ORDER BY id",
                row -> new Visit(row.getString("visit_date"), row.getString("description")),
                petId);
    }

    /** Says how to turn one row of the answer into an object. */
    private interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }

    /** Runs a SELECT and turns every row of the answer into an object. */
    private <T> List<T> query(String sql, RowReader<T> reader, Object... parameters) {
        try (Connection connection = DbConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);   // the first "?" is number 1, not 0
            }

            try (ResultSet result = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (result.next()) {                       // moves to the next row; false when none are left
                    rows.add(reader.read(result));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("The SQL failed: " + sql, e);
        }
    }

    /** Turns the current row into an Owner. The database uses snake_case column names. */
    private Owner toOwner(ResultSet row) throws SQLException {
        Owner owner = new Owner(
                row.getString("first_name"),
                row.getString("last_name"),
                row.getString("address"),
                row.getString("city"),
                row.getString("telephone"));
        owner.setId(row.getInt("id"));
        return owner;
    }
}