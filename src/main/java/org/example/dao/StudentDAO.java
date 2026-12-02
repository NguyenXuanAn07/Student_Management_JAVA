package org.example.dao;

import org.example.DatabaseConfig;
import org.example.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public List<Student> findAll() throws SQLException {
        String sql = """
                SELECT student_id, student_code, full_name, date_of_birth,
                       gender, email, phone, department_id
                FROM students
                ORDER BY student_id
                """;

        List<Student> students = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int studentId = resultSet.getInt("student_id");
                String studentCode = resultSet.getString("student_code");
                String fullName = resultSet.getString("full_name");
                String dateOfBirth = resultSet.getString("date_of_birth");
                String gender = resultSet.getString("gender");
                String email = resultSet.getString("email");
                String phone = resultSet.getString("phone");
                Integer departmentId = resultSet.getObject("department_id", Integer.class);

                Student student = new Student(studentId, studentCode, fullName,
                        dateOfBirth, gender, email, phone, departmentId);
                students.add(student);
            }
        }
        return students;
    }
}