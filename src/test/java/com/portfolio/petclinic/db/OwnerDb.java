package com.portfolio.petclinic.db;

import com.portfolio.petclinic.models.Owner;
import io.qameta.allure.Step;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reads owners straight from the database with SQL.
 * It only reads (SELECT). The app is the only thing that writes data, so a test can
 * never "fix" the data itself and hide a bug.
 */
public class OwnerDb {

    private static final String SELECT_OWNERS =
            "SELECT id, first_name, last_name, address, city, telephone FROM owners";

    /** Reads one owner row by its id. Empty if the table has no such row. */
    @Step("Database: read owner {id}")
    public Optional<Owner> findById(int id) {
        return queryOwners(SELECT_OWNERS + " WHERE id = ?", id).stream().findFirst();
    }

    /** Reads the owner rows whose last name is exactly this text. */
    @Step("Database: find owners by last name \"{lastName}\"")
    public List<Owner> findByLastName(String lastName) {
        return queryOwners(SELECT_OWNERS + " WHERE last_name = ? ORDER BY id", lastName);
    }

    /** Reads the owner rows whose last name starts with this text (letters only, no % or _). */
    @Step("Database: find owners whose last name starts with \"{prefix}\"")
    public List<Owner> findByLastNameStartingWith(String prefix) {
        return queryOwners(SELECT_OWNERS + " WHERE last_name LIKE ? ORDER BY id", prefix + "%");
    }

    /** Counts all rows in the owners table. */
    @Step("Database: count all owners")
    public int countAll() {
        try (Connection connection = DbConnection.open();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM owners");
             ResultSet result = statement.executeQuery()) {
            result.next();               // a COUNT query always returns exactly one row
            return result.getInt(1);     // column numbers start at 1
        } catch (SQLException e) {
            throw new IllegalStateException("Could not count the owners", e);
        }
    }

    /** Runs a SELECT and turns every row of the answer into an Owner. */
    private List<Owner> queryOwners(String sql, Object... parameters) {
        try (Connection connection = DbConnection.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);   // the first "?" is number 1, not 0
            }

            try (ResultSet result = statement.executeQuery()) {
                List<Owner> owners = new ArrayList<>();
                while (result.next()) {                       // moves to the next row; false when none are left
                    owners.add(toOwner(result));
                }
                return owners;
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