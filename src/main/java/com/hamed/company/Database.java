package com.hamed.company;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens the SQLite database and creates the schema with sample data on first use. */
public final class Database {
    private Database() {
    }

    public static Connection open(String path) throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        try (Statement statement = connection.createStatement()) {
            // SQLite ignores foreign keys unless every connection asks for them.
            statement.execute("PRAGMA foreign_keys = ON");
            if (isEmpty(statement)) {
                createSchema(connection, statement);
            }
            return connection;
        } catch (SQLException | RuntimeException e) {
            connection.close();
            throw e;
        }
    }

    private static boolean isEmpty(Statement statement) throws SQLException {
        try (ResultSet rs = statement.executeQuery(
                "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void createSchema(Connection connection, Statement statement) throws SQLException {
        connection.setAutoCommit(false);
        try {
            for (String sql : readResource("/schema.sql").split(";\\s*(\\R|$)")) {
                if (!sql.isBlank()) statement.executeUpdate(sql);
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    private static String readResource(String name) {
        try (InputStream in = Database.class.getResourceAsStream(name)) {
            if (in == null) throw new IllegalStateException("Missing resource " + name);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + name, e);
        }
    }
}
