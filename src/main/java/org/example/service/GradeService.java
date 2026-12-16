package org.example.service;
import org.example.exception.GradeIdValidationException;
import org.example.exception.GradeValidationException;
import org.example.dao.GradeDAO;
import org.example.model.Grade;
import org.example.model.Student;
import org.example.model.Subject;
import org.example.model.GradeRow;
import java.sql.SQLException;
import java.util.List;

public class GradeService {
    // DAO để tương tác với cơ sở dữ liệu
    private final GradeDAO gradeDAO = new GradeDAO();

    // Lấy tất cả các điểm từ database
    public List<Grade> findAll() throws SQLException {
        return gradeDAO.findAll();
    }

    // Thêm một điểm mới
    public void add(Grade grade) throws SQLException {
        validate(grade);
        gradeDAO.insert(grade);
    }

    // Cập nhật thông tin điểm
    public void update(Grade grade) throws SQLException {
        validate(grade);

        if (grade.getGradeId() <= 0) {
            throw new GradeIdValidationException("ID điểm không hợp lệ.");
        }

        gradeDAO.update(grade);
    }

    // Xóa một điểm theo ID
    public void delete(int gradeId) throws SQLException {
        if (gradeId <= 0) {
            throw new GradeIdValidationException("ID điểm không hợp lệ.");
        }

        gradeDAO.deleteById(gradeId);
    }

    // Tìm kiếm điểm theo ID
    private void validate(Grade grade) {
        if (grade == null) {
            throw new GradeValidationException("Thông tin điểm không được để trống.");
        }

        if (grade.getStudentId() <= 0 || grade.getSubjectId() <= 0) {
            throw new GradeValidationException("Hãy chọn sinh viên và môn học.");
        }

        if (grade.getSemester() == null || grade.getSemester().isBlank()) {
            throw new GradeValidationException("Học kỳ không được để trống.");
        }

        if (grade.getAcademicYear() == null || grade.getAcademicYear().isBlank()) {
            throw new GradeValidationException("Năm học không được để trống.");
        }

        if (grade.getScore() != null
                && (grade.getScore().signum() < 0
                || grade.getScore().compareTo(new java.math.BigDecimal("10")) > 0)) {
            throw new GradeValidationException("Điểm phải nằm trong khoảng 0 đến 10.");
        }
    }

    // Lấy tất cả các sinh viên từ database
    private final StudentService studentService = new StudentService();
    private final SubjectService subjectService = new SubjectService();

    public Grade findById(int gradeId) throws SQLException {
        return gradeDAO.findById(gradeId);
    }

    // Lấy tất cả các điểm từ database, bao gồm thông tin chi tiết của sinh viên và môn học
    public List<GradeRow> findAllRows() throws SQLException {
        return gradeDAO.findAllRows();
    }
}
