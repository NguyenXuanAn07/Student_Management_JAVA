package org.example.dao;
import java.sql.*;

import org.example.DatabaseConfig;
import org.example.model.Department;
import org.example.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    //Lấy tất cả sinh viên từ database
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
    // Thêm một sinh viên mới vào database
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
    // Cập nhật thông tin sinh viên trong database
    public boolean update(Student student) throws SQLException {
        String sql = """
                UPDATE students
                SET student_code = ?, full_name = ?, date_of_birth = ?, gender = ?, email = ?, phone = ?, department_id = ?
                WHERE student_id = ?""";
        try(Connection connection = DatabaseConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getStudentCode());
            statement.setString(2, student.getFullName());
            statement.setDate(3, Date.valueOf(student.getDateOfBirth()));
            statement.setString(4, student.getGender());
            statement.setString(5, student.getEmail());
            statement.setString(6, student.getPhone());

            if (student.getDepartmentId() == null) {
                statement.setNull(7, Types.INTEGER);
            } else {
                statement.setInt(7, student.getDepartmentId());
            }

            statement.setInt(8, student.getStudentId());

            return statement.executeUpdate() == 1;
        }
    }

    // Xóa một sinh viên khỏi database
    public boolean deleteById(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            return statement.executeUpdate() == 1;
        }
    }

    // Tìm kiếm sinh viên theo mã sinh viên hay tên sinh viên
    public List<Student> search(String keyword) throws SQLException {
        String sql = """
            SELECT student_id, student_code, full_name, date_of_birth,
                   gender, email, phone, department_id
            FROM students
            WHERE student_code LIKE ? OR full_name LIKE ?
            ORDER BY student_id
            """;

        List<Student> students = new ArrayList<>();
        String pattern = "%" + keyword.trim() + "%";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, pattern);
            statement.setString(2, pattern);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    int departmentId = result.getInt("department_id");
                    Integer nullableDepartmentId =
                            result.wasNull() ? null : departmentId;

                    students.add(new Student(
                            result.getInt("student_id"),
                            result.getString("student_code"),
                            result.getString("full_name"),
                            result.getString("date_of_birth"),
                            result.getString("gender"),
                            result.getString("email"),
                            result.getString("phone"),
                            nullableDepartmentId
                    ));
                }
            }
        }

        return students;
    }

    public Student findById(int studentId) {
        String sql = """
            SELECT student_id, student_code, full_name, date_of_birth,
                   gender, email, phone, department_id
            FROM students
            WHERE student_id = ?
            """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    int departmentId = result.getInt("department_id");
                    Integer nullableDepartmentId =
                            result.wasNull() ? null : departmentId;

                    return new Student(
                            result.getInt("student_id"),
                            result.getString("student_code"),
                            result.getString("full_name"),
                            result.getString("date_of_birth"),
                            result.getString("gender"),
                            result.getString("email"),
                            result.getString("phone"),
                            nullableDepartmentId
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    //Lấy tất cả khoa từ database
    public List<Department> findAllDepartments() throws SQLException {
        String sql = "SELECT department_id, department_code, department_name FROM departments ORDER BY department_id";

        List<Department> departments = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int departmentId = resultSet.getInt("department_id");
                String departmentName = resultSet.getString("department_name");

                Department department = new Department(
                        resultSet.getInt("department_id"),
                        resultSet.getString("department_code"),
                        resultSet.getString("department_name")
                );
                departments.add(department);
            }
        }
        return departments;
    }
}