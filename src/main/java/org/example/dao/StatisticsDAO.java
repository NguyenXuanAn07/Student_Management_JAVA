package org.example.dao;

import org.example.DatabaseConfig;
import org.example.model.StudentGpaStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatisticsDAO {
    public List<StudentGpaStats> findStudentGpa() throws SQLException {
        String sql = """
                SELECT s.student_id,
                       s.student_code,
                       s.full_name,
                       d.department_name,
                       ROUND(
                           SUM(g.score * sub.credits)
                           / NULLIF(SUM(sub.credits), 0),
                           2
                       ) AS gpa
                FROM students s
                LEFT JOIN departments d
                       ON d.department_id = s.department_id
                LEFT JOIN grades g
                       ON g.student_id = s.student_id
                      AND g.score IS NOT NULL
                LEFT JOIN subjects sub
                       ON sub.subject_id = g.subject_id
                GROUP BY s.student_id,
                         s.student_code,
                         s.full_name,
                         d.department_name
                ORDER BY s.student_code
                """;

        List<StudentGpaStats> result = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                result.add(new StudentGpaStats(
                        rows.getInt("student_id"),
                        rows.getString("student_code"),
                        rows.getString("full_name"),
                        rows.getString("department_name"),
                        rows.getBigDecimal("gpa"),
                        null
                ));
            }
        }

        return result;
    }
}