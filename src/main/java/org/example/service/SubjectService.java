package org.example.service;

import org.example.dao.SubjectDAO;
import org.example.exception.SubjectException.*;
import org.example.model.Subject;

import java.sql.SQLException;
import java.util.List;

public class SubjectService {
    // DAO để truy xuất dữ liệu môn học từ database
    private final SubjectDAO subjectDAO = new SubjectDAO();

    //  Lấy tất cả các môn học từ database
    public List<Subject> findAllSubjects() throws SQLException {
        return subjectDAO.findAll();
    }

    // Thêm một môn học mới
    public void add(Subject subject) throws SQLException {
        validate(subject);
        subjectDAO.insert(subject);
    }

    // Cập nhật thông tin môn học
    public void update(Subject subject) throws SQLException {
        validate(subject);

        if (subject.getSubjectId() <= 0) {
            throw new SubjectIdValidationException("ID môn học không hợp lệ.");
        }

        subjectDAO.update(subject);
    }

    public void delete(int subjectId) throws SQLException {
        if (subjectId <= 0) {
            throw new SubjectIdValidationException("ID môn học không hợp lệ.");
        }

        subjectDAO.deleteById(subjectId);
    }

    // Tìm kiếm môn học theo ID
    public Subject findById(int subjectId) throws SQLException {
        return subjectDAO.findById(subjectId);
    }

    private void validate(Subject subject) {
        if (subject == null) {
            throw new SubjectBaseException("Thông tin môn học không được để trống.");
        }
        if (subject.getSubjectCode() == null || subject.getSubjectCode().isBlank()) {
            throw new SubjectCodeValidationException("Mã môn không được để trống.");
        }
        if (subject.getSubjectName() == null || subject.getSubjectName().isBlank()) {
            throw new SubjectNameValidationException("Tên môn không được để trống.");
        }
        if (subject.getCredits() < 1 || subject.getCredits() > 30) {
            throw new SubjectCreditValidationException("Số tín chỉ phải từ 1 đến 30.");
        }
    }
}


