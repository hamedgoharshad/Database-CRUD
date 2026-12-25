package com.hamed.company;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

/** Read-only reports over the company database. */
public final class Reports {
    private static final Pattern DATE = Pattern.compile("\\d{4}/(0[1-9]|1[0-2])/(0[1-9]|[12]\\d|3[01])");

    private final Connection connection;

    public Reports(Connection connection) {
        this.connection = connection;
    }

    public Table projects() throws SQLException {
        return query("""
                SELECT p.Id, p.Name, p.StartDate, p.ReleaseDate, p.IsPublic,
                       m.Name AS Manager, l.Name AS Language, f.Name AS Platform
                FROM Project p
                JOIN ProjectManager m ON m.PersonalId = p.PmId
                JOIN Language l ON l.Id = p.LanguageId
                JOIN Platform f ON f.Id = p.PlatformId
                ORDER BY p.Id""");
    }

    public Table departments() throws SQLException {
        return query("SELECT Id, Name FROM Department ORDER BY Id");
    }

    public Table projectsStartedAfter(String date) throws SQLException {
        return query("SELECT Name, StartDate FROM Project WHERE StartDate > ? ORDER BY StartDate", checkedDate(date));
    }

    /** Documents of the whole company modified after the given project started. */
    public Table documentsModifiedSinceStartOf(String project) throws SQLException {
        return query("""
                SELECT COUNT(d.Id) AS Documents
                FROM Project p LEFT JOIN Document d ON d.LastModified > p.StartDate
                WHERE p.Name = ?
                GROUP BY p.Id""", project);
    }

    public Table totalServerPower(boolean online) throws SQLException {
        return query("SELECT COALESCE(SUM(Power), 0) AS Power FROM Server WHERE IsOnline = ?", online ? 1 : 0);
    }

    public Table openTasks(String project, String today) throws SQLException {
        return query("""
                SELECT t.Description, t.Deadline
                FROM Task t JOIN Project p ON p.Id = t.ProjectId
                WHERE p.Name = ? AND t.Deadline > ?
                ORDER BY t.Deadline""", project, checkedDate(today));
    }

    /** Core i5 computers of a brand that belong to an Android developer. */
    public Table androidDevelopersComputers(String brand) throws SQLException {
        return query("""
                SELECT c.Id, c.Brand, c.Config, e.Name AS Developer
                FROM Computer c JOIN Employee e ON e.PersonalId = c.DeveloperId
                WHERE c.Brand = ? COLLATE NOCASE AND c.Config = 'i5' AND e.Skill = 'android'
                ORDER BY c.Id""", brand);
    }

    public Table busiestManagers(int limit) throws SQLException {
        if (limit < 1) throw new IllegalArgumentException("The number of managers must be positive");
        return query("""
                SELECT m.PersonalId, m.Name, COUNT(*) AS Tasks
                FROM Task t JOIN ProjectManager m ON m.PersonalId = t.PmId
                GROUP BY m.PersonalId
                ORDER BY Tasks DESC, m.PersonalId
                LIMIT ?""", limit);
    }

    private Table query(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) ps.setObject(i + 1, parameters[i]);
            try (ResultSet rs = ps.executeQuery()) {
                return Table.read(rs);
            }
        }
    }

    /** Dates are compared as text, so anything but yyyy/MM/dd would silently give wrong results. */
    private static String checkedDate(String date) {
        if (!DATE.matcher(date).matches()) {
            throw new IllegalArgumentException("Dates must look like 1395/01/01 but got: " + date);
        }
        return date;
    }
}
