package org.example.service;

import org.example.dao.SubjectDAO;
import org.example.model.Subject;

import org.example.model.Student;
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


}