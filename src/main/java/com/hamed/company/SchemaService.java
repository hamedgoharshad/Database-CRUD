package com.hamed.company;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Creates and changes tables.
 *
 * <p>JDBC cannot bind identifiers or types as parameters, so every name is checked against
 * a strict pattern and quoted, and every type against a whitelist, before it reaches SQL.
 */
public final class SchemaService {
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]{0,62}");
    private static final Pattern TYPE = Pattern.compile(
            "INTEGER|REAL|TEXT|BLOB|NUMERIC|DATE|VARCHAR ?\\(\\d{1,5}\\)", Pattern.CASE_INSENSITIVE);

    private final Connection connection;

    public SchemaService(Connection connection) {
        this.connection = connection;
    }

    public List<String> tables() throws SQLException {
        return query("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%' ORDER BY name");
    }

    public List<String> columns(String table) throws SQLException {
        requireTable(table);
        return query("SELECT name FROM pragma_table_info(?)", table);
    }

    /** Creates a table with an auto-increment {@code Id} plus the given columns (name to type). */
    public void createTable(String table, Map<String, String> columns) throws SQLException {
        String name = quoted(table);
        if (exists(table)) throw new IllegalArgumentException("Table already exists: " + table);
        String definition = columns.entrySet().stream()
                .map(column -> ", " + quoted(column.getKey()) + " " + checkedType(column.getValue()))
                .collect(Collectors.joining());
        execute("CREATE TABLE " + name + " (Id INTEGER PRIMARY KEY AUTOINCREMENT" + definition + ")");
    }

    public void addColumn(String table, String column, String type) throws SQLException {
        requireTable(table);
        execute("ALTER TABLE " + quoted(table) + " ADD COLUMN " + quoted(column) + " " + checkedType(type));
    }

    public void renameTable(String table, String newName) throws SQLException {
        requireTable(table);
        execute("ALTER TABLE " + quoted(table) + " RENAME TO " + quoted(newName));
    }

    public void renameColumn(String table, String column, String newName) throws SQLException {
        if (columns(table).stream().noneMatch(column::equalsIgnoreCase)) {
            throw new IllegalArgumentException("No column " + column + " in table " + table);
        }
        execute("ALTER TABLE " + quoted(table) + " RENAME COLUMN " + quoted(column) + " TO " + quoted(newName));
    }

    public void dropTable(String table) throws SQLException {
        requireTable(table);
        execute("DROP TABLE " + quoted(table));
    }

    private boolean exists(String table) throws SQLException {
        return !query("SELECT name FROM sqlite_master WHERE type = 'table' AND name = ? COLLATE NOCASE", table).isEmpty();
    }

    private void requireTable(String table) throws SQLException {
        if (!exists(table)) throw new IllegalArgumentException("Table not found: " + table);
    }

    private static String quoted(String identifier) {
        if (!IDENTIFIER.matcher(identifier).matches()) {
            throw new IllegalArgumentException("Not a valid name: " + identifier);
        }
        return '"' + identifier + '"';
    }

    private static String checkedType(String type) {
        if (!TYPE.matcher(type).matches()) throw new IllegalArgumentException("Unsupported column type: " + type);
        return type;
    }

    private void execute(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    private List<String> query(String sql, String... parameters) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) ps.setString(i + 1, parameters[i]);
            try (ResultSet rs = ps.executeQuery()) {
                return Table.read(rs).column("name");
            }
        }
    }
}
