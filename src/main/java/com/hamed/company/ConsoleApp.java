package com.hamed.company;

import java.io.PrintStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Text menu. Reads input and prints results; all SQL lives in the classes it delegates to. */
public final class ConsoleApp {
    @FunctionalInterface
    private interface Action {
        void run() throws SQLException;
    }

    private record MenuItem(String title, Action action) {
    }

    private final Connection connection;
    private final Reports reports;
    private final EmployeeRepository employees;
    private final SchemaService schema;
    private final Scanner in;
    private final PrintStream out;
    private final Map<String, MenuItem> menu = new LinkedHashMap<>();

    public ConsoleApp(Connection connection, Scanner in, PrintStream out) {
        this.connection = connection;
        this.reports = new Reports(connection);
        this.employees = new EmployeeRepository(connection);
        this.schema = new SchemaService(connection);
        this.in = in;
        this.out = out;
        buildMenu();
    }

    private void buildMenu() {
        item("List projects", () -> out.println(reports.projects()));
        item("List departments", () -> out.println(reports.departments()));
        item("List employees", () -> employees.findAll().forEach(out::println));
        item("Add an employee", () -> out.println("Added " + employees.add(
                ask("Name"), askInt("Age"), ask("Skill"), askInt("Department id"))));
        item("Update an employee", this::updateEmployee);
        item("Delete an employee", () ->
                out.println(employees.delete(askInt("Employee id")) ? "Deleted" : "Employee not found"));
        item("Oldest employees", () -> employees.findOldest(askInt("How many")).forEach(out::println));
        item("Projects started after a date", () ->
                out.println(reports.projectsStartedAfter(ask("Date (like 1395/01/01)"))));
        item("Documents modified since a project started", () ->
                out.println(reports.documentsModifiedSinceStartOf(ask("Project name"))));
        item("Total power of online or offline servers", () ->
                out.println(reports.totalServerPower(askYesNo("Online servers"))));
        item("Open tasks of a project", () ->
                out.println(reports.openTasks(ask("Project name"), ask("Today (like 1399/01/01)"))));
        item("Core i5 computers of Android developers", () ->
                out.println(reports.androidDevelopersComputers(ask("Brand (Hp, Asus, Acer, Apple, ...)"))));
        item("Managers with the most tasks", () -> out.println(reports.busiestManagers(askInt("How many"))));
        item("List tables", () -> schema.tables().forEach(out::println));
        item("Create a table", this::createTable);
        item("Add a column", () -> {
            schema.addColumn(ask("Table"), ask("Column"), ask("Type (INTEGER, TEXT, VARCHAR(20), ...)"));
            out.println("Column added");
        });
        item("Rename a table", () -> {
            schema.renameTable(ask("Table"), ask("New name"));
            out.println("Table renamed");
        });
        item("Rename a column", () -> {
            schema.renameColumn(ask("Table"), ask("Column"), ask("New name"));
            out.println("Column renamed");
        });
        item("Drop a table", this::dropTable);
        item("Run your own SQL", () -> runSql(ask("SQL")));
    }

    private void item(String title, Action action) {
        menu.put(String.valueOf(menu.size() + 1), new MenuItem(title, action));
    }

    /** Runs until the user enters 0 or the input ends. */
    public void run() {
        try {
            while (true) {
                out.println();
                menu.forEach((key, item) -> out.printf("%3s. %s%n", key, item.title()));
                out.println("  0. Exit");
                String choice = ask("Choose");
                if (choice.equals("0")) return;
                MenuItem item = menu.get(choice);
                if (item == null) {
                    out.println("There is no option " + choice);
                    continue;
                }
                try {
                    item.action().run();
                } catch (SQLException | IllegalArgumentException e) {
                    out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException endOfInput) {
            out.println();
        }
    }

    private void updateEmployee() throws SQLException {
        int id = askInt("Employee id");
        if (employees.find(id).isEmpty()) {
            out.println("Employee not found");
            return;
        }
        employees.update(new Employee(id, ask("Name"), askInt("Age"), ask("Skill"), askInt("Department id")));
        out.println("Updated");
    }

    private void createTable() throws SQLException {
        String table = ask("Table");
        Map<String, String> columns = new LinkedHashMap<>();
        String column;
        while (!(column = ask("Column name, or 'done'")).equalsIgnoreCase("done")) {
            columns.put(column, ask("Type (INTEGER, TEXT, VARCHAR(20), ...)"));
        }
        schema.createTable(table, columns);
        out.println("Table created");
    }

    private void dropTable() throws SQLException {
        String table = ask("Table");
        if (askYesNo("Drop " + table + " and all its data")) {
            schema.dropTable(table);
            out.println("Table dropped");
        }
    }

    /** Runs what the user typed on purpose; this is the only place that executes raw SQL. */
    private void runSql(String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            if (statement.execute(sql)) {
                try (ResultSet rs = statement.getResultSet()) {
                    out.println(Table.read(rs));
                }
            } else {
                out.println(statement.getUpdateCount() + " rows affected");
            }
        }
    }

    private String ask(String prompt) {
        while (true) {
            out.print(prompt + ": ");
            String line = in.nextLine().trim();
            if (!line.isEmpty()) return line;
        }
    }

    private int askInt(String prompt) {
        while (true) {
            String line = ask(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.println("Please enter a whole number");
            }
        }
    }

    private boolean askYesNo(String prompt) {
        while (true) {
            String line = ask(prompt + " (y/n)").toLowerCase();
            if (line.equals("y")) return true;
            if (line.equals("n")) return false;
        }
    }
}
