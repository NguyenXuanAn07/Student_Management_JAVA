package org.example.dao;

import org.example.DatabaseConfig;
import org.example.model.Grade;
import org.example.model.GradeRow;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {
    // Lấy tất cả các điểm từ database
    public List<Grade> findAll() throws SQLException {
        String sql = """
                SELECT g.grade_id, g.student_id, s.student_code, s.full_name,
                                        g.subject_id, sub.subject_code, sub.subject_name,
                                        g.semester, g.academic_year, g.score
                                 FROM grades g
                                 JOIN students s ON s.student_id = g.student_id
                                 JOIN subjects sub ON sub.subject_id = g.subject_id
                                 ORDER BY g.grade_id
                """;

        List<Grade> grades = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                grades.add(new Grade(
                        result.getInt("grade_id"),
                        result.getInt("student_id"),
                        result.getInt("subject_id"),
                        result.getString("semester"),
                        result.getString("academic_year"),
                        result.getBigDecimal("score")
                ));
            }
        }

        return grades;
    }

    // Thêm một điểm mới vào database
    public boolean insert(Grade grade) throws SQLException {
        String sql = """
            INSERT INTO grades
                (student_id, subject_id, semester, academic_year, score)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, grade.getStudentId());
            statement.setInt(2, grade.getSubjectId());
            statement.setString(3, grade.getSemester());
            statement.setString(4, grade.getAcademicYear());

            if (grade.getScore() == null) {
                statement.setNull(5, java.sql.Types.DECIMAL);
            } else {
                statement.setBigDecimal(5, grade.getScore());
            }

            return statement.executeUpdate() == 1;
        }
    }

    // Cập nhật một điểm trong database
    public boolean update(Grade grade) throws SQLException {
        String sql = """
            UPDATE grades
            SET student_id = ?,
                subject_id = ?,
                semester = ?,
                academic_year = ?,
                score = ?
            WHERE grade_id = ?
            """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, grade.getStudentId());
            statement.setInt(2, grade.getSubjectId());
            statement.setString(3, grade.getSemester());
            statement.setString(4, grade.getAcademicYear());

            if (grade.getScore() == null) {
                statement.setNull(5, java.sql.Types.DECIMAL);
            } else {
                statement.setBigDecimal(5, grade.getScore());
            }

            statement.setInt(6, grade.getGradeId());

            return statement.executeUpdate() == 1;
        }
    }

    // Xóa một điểm khỏi database
    public boolean deleteById(int gradeId) throws SQLException {
        String sql = "DELETE FROM grades WHERE grade_id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gradeId);
            return statement.executeUpdate() == 1;
        }
    }

    // Tìm kiếm điểm theo ID
    public Grade findById(int gradeId) throws SQLException {
        String sql = """
            SELECT grade_id, student_id, subject_id,
                   semester, academic_year, score
            FROM grades
            WHERE grade_id = ?
            """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, gradeId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return new Grade(
                        result.getInt("grade_id"),
                        result.getInt("student_id"),
                        result.getInt("subject_id"),
                        result.getString("semester"),
                        result.getString("academic_year"),
                        result.getBigDecimal("score")
                );
            }
        }
    }

    // Tìm kiếm điểm theo ID và trả về thông tin chi tiết của sinh viên và môn học
    public List<GradeRow> findAllRows() throws SQLException {
        String sql = """
            SELECT g.grade_id,
                   s.student_code,
                   s.full_name AS student_name,
                   sub.subject_code,
                   sub.subject_name,
                   g.semester,
                   g.academic_year,
                   g.score
            FROM grades g
            JOIN students s ON s.student_id = g.student_id
            JOIN subjects sub ON sub.subject_id = g.subject_id
            ORDER BY g.grade_id
            """;

        List<GradeRow> rows = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                rows.add(new GradeRow(
                        result.getInt("grade_id"),
                        result.getString("student_code"),
                        result.getString("student_name"),
                        result.getString("subject_code"),
                        result.getString("subject_name"),
                        result.getString("semester"),
                        result.getString("academic_year"),
                        result.getBigDecimal("score")
                ));
            }
        }

        return rows;
    }

    // Kiểm tra xem sinh viên đã có điểm cho môn học trong học kỳ và năm học cụ thể chưa
    public boolean existsForAttempt(
            int studentId,
            int subjectId,
            String semester,
            String academicYear
    ) throws SQLException {
        String sql = """
            SELECT 1
            FROM grades
            WHERE student_id = ?
              AND subject_id = ?
              AND semester = ?
              AND academic_year = ?
            LIMIT 1
            """;

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);
            statement.setInt(2, subjectId);
            statement.setString(3, semester);
            statement.setString(4, academicYear);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }


}