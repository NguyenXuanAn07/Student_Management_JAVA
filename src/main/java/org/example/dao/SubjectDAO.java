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

    // Thêm một môn học mới vào database
    public boolean insert(Subject subject) throws SQLException {
        String sql = """
            INSERT INTO subjects (subject_code, subject_name, credits)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subject.getSubjectCode());
            statement.setString(2, subject.getSubjectName());
            statement.setInt(3, subject.getCredits());

            return statement.executeUpdate() == 1;
        }
    }

    // Cập nhật thông tin môn học trong database
    public boolean update(Subject subject) throws SQLException {
        String sql = """
            
                UPDATE subjects
            SET subject_code = ?, subject_name = ?, credits = ?
            WHERE subject_id = ?
            """ ;
        try(Connection connection = DatabaseConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subject.getSubjectCode());
            statement.setString(2, subject.getSubjectName());
            statement.setInt(3, subject.getCredits());
            statement.setInt(4, subject.getSubjectId());

            return statement.executeUpdate() == 1;
        }
    }

    // Xóa một môn học theo ID
    public boolean deleteById(int subjectId) throws SQLException {
        String sql = "DELETE FROM subjects WHERE subject_id = ?";
        try(Connection connection = DatabaseConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, subjectId);

            return statement.executeUpdate() == 1;
        }
    }

    // Tìm kiếm môn học theo ID
    public Subject findById(int subjectId) throws SQLException {
        String sql = """
            SELECT subject_id, subject_code, subject_name, credits
            FROM subjects
            WHERE subject_id = ?
            """;
        try {
            PreparedStatement statement = DatabaseConfig.getConnection().prepareStatement(sql);
            statement.setInt(1, subjectId);
            ResultSet result = statement.executeQuery();
            if (result.next()) {
                return new Subject(
                    result.getInt("subject_id"),
                    result.getString("subject_code"),
                    result.getString("subject_name"),
                    result.getInt("credits")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}