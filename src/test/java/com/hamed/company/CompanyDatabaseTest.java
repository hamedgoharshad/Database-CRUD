package com.hamed.company;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class CompanyDatabaseTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private Connection connection;
    private Reports reports;
    private EmployeeRepository employees;
    private SchemaService schema;

    @Before
    public void open() throws SQLException {
        connection = Database.open(":memory:");
        reports = new Reports(connection);
        employees = new EmployeeRepository(connection);
        schema = new SchemaService(connection);
    }

    @After
    public void close() throws SQLException {
        connection.close();
    }

    @Test
    public void reopeningKeepsTheData() throws SQLException {
        String path = folder.getRoot().toPath().resolve("company.db").toString();
        try (Connection first = Database.open(path)) {
            new EmployeeRepository(first).add("sara", 30, "android", 1);
        }
        try (Connection second = Database.open(path)) {
            assertEquals(11, new EmployeeRepository(second).findAll().size());
        }
    }

    @Test
    public void employeeCrudRoundTrip() throws SQLException {
        Employee added = employees.add("sara", 30, "android", 1);
        assertEquals(added, employees.find(added.id()).orElseThrow());

        Employee older = new Employee(added.id(), "sara", 31, "kotlin", 2);
        assertTrue(employees.update(older));
        assertEquals(older, employees.find(added.id()).orElseThrow());

        assertTrue(employees.delete(added.id()));
        assertTrue(employees.find(added.id()).isEmpty());
        assertFalse(employees.delete(added.id()));
        assertFalse(employees.update(older));
    }

    @Test
    public void constraintsAreEnforced() {
        assertThrows(SQLException.class, () -> employees.add("sara", 30, "android", 999));
        assertThrows(SQLException.class, () -> employees.add("sara", 3, "android", 1));
    }

    @Test
    public void deletingAnEmployeeReleasesTheirComputer() throws SQLException {
        assertTrue(employees.delete(1));
        assertTrue(reports.androidDevelopersComputers("Hp").rows().isEmpty());
    }

    @Test
    public void oldestEmployees() throws SQLException {
        assertEquals(List.of("kianush", "maryam"), employees.findOldest(2).stream().map(Employee::name).toList());
        assertThrows(IllegalArgumentException.class, () -> employees.findOldest(0));
    }

    @Test
    public void datesWithinTheSameYearCompareCorrectly() throws SQLException {
        // The old data mixed 1396-11-01 with 1396/06/01, which sorted wrongly as text.
        assertEquals(List.of("Editor", "laundry", "reminder"),
                reports.projectsStartedAfter("1396/06/01").column("Name"));
        assertThrows(IllegalArgumentException.class, () -> reports.projectsStartedAfter("1396-06-01"));
        assertThrows(IllegalArgumentException.class, () -> reports.projectsStartedAfter("1396/13/01"));
    }

    @Test
    public void reportsReturnTheExpectedRows() throws SQLException {
        assertEquals(10, reports.projects().rows().size());
        assertEquals(10, reports.departments().rows().size());
        assertEquals(List.of("505784"), reports.totalServerPower(true).column("Power"));
        assertEquals(List.of("78536"), reports.totalServerPower(false).column("Power"));
        assertEquals(List.of("9"), reports.documentsModifiedSinceStartOf("Uber").column("Documents"));
        assertTrue(reports.documentsModifiedSinceStartOf("nope").rows().isEmpty());
        assertEquals(List.of("add dark mode"), reports.openTasks("Editor", "1400/01/01").column("Description"));
        assertEquals(List.of("hamed"), reports.androidDevelopersComputers("hp").column("Developer"));
        assertEquals(List.of("alborz"), reports.busiestManagers(1).column("Name"));
    }

    @Test
    public void tableLifecycle() throws SQLException {
        schema.createTable("Game", Map.of("Title", "VARCHAR(20)"));
        schema.addColumn("Game", "Price", "REAL");
        schema.renameColumn("Game", "Title", "Name");
        schema.renameTable("Game", "VideoGame");
        assertEquals(List.of("Id", "Name", "Price"), schema.columns("VideoGame"));
        schema.dropTable("VideoGame");
        assertFalse(schema.tables().contains("VideoGame"));
    }

    @Test
    public void injectionThroughIdentifiersIsRejected() throws SQLException {
        String attack = "x (a); DROP TABLE Employee; --";
        assertThrows(IllegalArgumentException.class, () -> schema.createTable(attack, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> schema.dropTable(attack));
        assertThrows(IllegalArgumentException.class, () -> schema.createTable("Ok", Map.of("a", "TEXT); DROP TABLE Employee")));
        assertThrows(IllegalArgumentException.class, () -> schema.addColumn("Employee", "a b", "TEXT"));
        assertTrue(schema.tables().contains("Employee"));
    }

    @Test
    public void menuSurvivesBadInputAndEndOfInput() {
        String output = runMenu("99\n7\nabc\n2\n8\nyesterday\n20\nSELECT nope\n20\nSELECT 1 AS One\n");
        assertTrue(output, output.contains("There is no option 99"));
        assertTrue(output, output.contains("Please enter a whole number"));
        assertTrue(output, output.contains("kianush"));
        assertTrue(output, output.contains("Dates must look like"));
        assertTrue(output, output.contains("Error: "));
        assertTrue(output, output.contains("One"));
    }

    @Test
    public void droppingATableNeedsConfirmation() throws SQLException {
        runMenu("19\nProject_Server\nn\n0\n");
        assertTrue(schema.tables().contains("Project_Server"));
        runMenu("19\nProject_Server\ny\n0\n");
        assertFalse(schema.tables().contains("Project_Server"));
    }

    private String runMenu(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ConsoleApp(connection, new Scanner(input), new PrintStream(bytes)).run();
        return bytes.toString();
    }
}
