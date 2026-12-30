package com.portfolio.petclinic.db;

import com.portfolio.petclinic.config.ConfigReader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens connections to the PetClinic database.
 * The address, user and password come from config.properties.
 */
public final class DbConnection {

    private DbConnection() {
        // Utility class.
    }

    /**
     * Opens a new connection. The caller must close it again; the easy way is try-with-resources:
     * try (Connection connection = DbConnection.open()) { ... }
     */
    public static Connection open() {
        String url = ConfigReader.get("db.url");
        try {
            return DriverManager.getConnection(
                    url,
                    ConfigReader.get("db.user"),
                    ConfigReader.get("db.password"));
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not connect to the database at " + url
                            + ". Is the Docker stack running? (docker compose up -d)", e);
        }
    }
}