package com.partpicker.db;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens SQLite connections and makes sure the schema exists. */
public final class Database {

    private Database() {
    }

    /** Default location: ~/.partpicker/partpicker.db */
    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".partpicker", "partpicker.db");
    }

    public static Connection open(Path file) throws SQLException {
        try {
            Files.createDirectories(file.getParent());
        } catch (java.io.IOException e) {
            throw new SQLException("Cannot create database folder", e);
        }
        return init(DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath()));
    }

    /** Used by the tests. */
    public static Connection openInMemory() throws SQLException {
        return init(DriverManager.getConnection("jdbc:sqlite::memory:"));
    }

    private static Connection init(Connection c) throws SQLException {
        try (Statement st = c.createStatement()) {
            st.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS parts (
                        id            INTEGER PRIMARY KEY AUTOINCREMENT,
                        name          TEXT NOT NULL,
                        category      TEXT NOT NULL,
                        status        TEXT NOT NULL,
                        buy_price     REAL NOT NULL,
                        sell_price    REAL,
                        item_condition TEXT,
                        purchase_date TEXT NOT NULL,
                        sold_date     TEXT,
                        notes         TEXT
                    )
                    """);
        }
        return c;
    }
}
