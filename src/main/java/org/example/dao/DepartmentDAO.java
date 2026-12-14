package org.example.dao;

import org.example.DatabaseConfig;
import org.example.model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    public List<Department> findAll() throws SQLException {
        String sql = """
                SELECT department_id, department_code, department_name
                FROM departments
                ORDER BY department_name
                """;

        List<Department> departments = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                departments.add(new Department(
                        result.getInt("department_id"),
                        result.getString("department_code"),
                        result.getString("department_name")
                ));
            }
        }

        return departments;
    }
}