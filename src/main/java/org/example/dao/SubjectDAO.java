package org.example.dao;

import org.example.DatabaseConfig;
import org.example.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {
    // Lấy tất cả các môn học từ database
    public List<Subject> findAll() throws SQLException {
        String sql = """
                SELECT subject_id, subject_code, subject_name, credits
                FROM subjects
                ORDER BY subject_name
                """;

        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                subjects.add(new Subject(
                        result.getInt("subject_id"),
                        result.getString("subject_code"),
                        result.getString("subject_name"),
                        result.getInt("credits")
                ));
            }
        }

        return subjects;
    }
}