package com.hamed.company;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Create, read, update and delete employees. */
public final class EmployeeRepository {
    private static final String SELECT = "SELECT PersonalId, Name, Age, Skill, DepartmentId FROM Employee ";

    private final Connection connection;

    public EmployeeRepository(Connection connection) {
        this.connection = connection;
    }

    public Employee add(String name, int age, String skill, int departmentId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO Employee (Name, Age, Skill, DepartmentId) VALUES (?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, name, age, skill, departmentId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Employee(keys.getInt(1), name, age, skill, departmentId);
            }
        }
    }

    public Optional<Employee> find(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(SELECT + "WHERE PersonalId = ?")) {
            ps.setInt(1, id);
            return read(ps).stream().findFirst();
        }
    }

    public List<Employee> findAll() throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(SELECT + "ORDER BY PersonalId")) {
            return read(ps);
        }
    }

    public List<Employee> findOldest(int limit) throws SQLException {
        if (limit < 1) throw new IllegalArgumentException("The number of employees must be positive");
        try (PreparedStatement ps = connection.prepareStatement(SELECT + "ORDER BY Age DESC, PersonalId LIMIT ?")) {
            ps.setInt(1, limit);
            return read(ps);
        }
    }

    /** @return false when no employee has this id */
    public boolean update(Employee employee) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "UPDATE Employee SET Name = ?, Age = ?, Skill = ?, DepartmentId = ? WHERE PersonalId = ?")) {
            bind(ps, employee.name(), employee.age(), employee.skill(), employee.departmentId());
            ps.setInt(5, employee.id());
            return ps.executeUpdate() == 1;
        }
    }

    /** @return false when no employee has this id */
    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM Employee WHERE PersonalId = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private static void bind(PreparedStatement ps, String name, int age, String skill, int departmentId)
            throws SQLException {
        ps.setString(1, name);
        ps.setInt(2, age);
        ps.setString(3, skill);
        ps.setInt(4, departmentId);
    }

    private static List<Employee> read(PreparedStatement ps) throws SQLException {
        List<Employee> result = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Employee(rs.getInt("PersonalId"), rs.getString("Name"), rs.getInt("Age"),
                        rs.getString("Skill"), rs.getInt("DepartmentId")));
            }
        }
        return result;
    }
}
