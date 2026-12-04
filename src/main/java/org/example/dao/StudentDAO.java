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
    public boolean insert(Student student) throws SQLException {
        String sql = """
            INSERT INTO students(student_code, full_name, date_of_birth, gender, email, phone, department_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getStudentCode());
            statement.setString(2, student.getFullName());
            statement.setString(3, student.getDateOfBirth());
            statement.setString(4, student.getGender());
            statement.setString(5, student.getEmail());
            statement.setString(6, student.getPhone());

            if (student.getDepartmentId() == null) {
                statement.setNull(7, java.sql.Types.INTEGER);
            } else {
                statement.setInt(7, student.getDepartmentId());
            }

            return statement.executeUpdate() == 1;
        }
    }
}