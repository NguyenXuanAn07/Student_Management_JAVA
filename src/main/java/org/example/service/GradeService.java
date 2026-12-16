package org.example.service;
import org.example.exception.GradeException.GradeIdValidationException;
import org.example.exception.GradeException.GradeBaseException;
import org.example.dao.GradeDAO;
import org.example.model.Grade;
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


    // Thêm một điểm mới, nhưng kiểm tra xem sinh viên đã có điểm môn học đó trong học kỳ và năm học đã chọn chưa
    public void add(Grade grade) throws SQLException {
        validate(grade);

        if (gradeDAO.existsForAttempt(
                grade.getStudentId(),
                grade.getSubjectId(),
                grade.getSemester(),
                grade.getAcademicYear()
        )) {
            throw new GradeBaseException(
                    "Sinh viên đã có điểm môn này trong học kỳ và năm học đã chọn."
            );
        }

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
            throw new GradeBaseException("Thông tin điểm không được để trống.");
        }

        if (grade.getStudentId() <= 0 || grade.getSubjectId() <= 0) {
            throw new GradeBaseException("Hãy chọn sinh viên và môn học.");
        }

        if (grade.getSemester() == null || grade.getSemester().isBlank()) {
            throw new GradeBaseException("Học kỳ không được để trống.");
        }

        if (grade.getAcademicYear() == null || grade.getAcademicYear().isBlank()) {
            throw new GradeBaseException("Năm học không được để trống.");
        }

        if (grade.getScore() != null
                && (grade.getScore().signum() < 0
                || grade.getScore().compareTo(new java.math.BigDecimal("10")) > 0)) {
            throw new GradeBaseException("Điểm phải nằm trong khoảng 0 đến 10.");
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
