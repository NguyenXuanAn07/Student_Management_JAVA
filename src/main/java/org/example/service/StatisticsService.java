package org.example.service;

import org.example.dao.StatisticsDAO;
import org.example.model.StudentGpaStats;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatisticsService {
    private final StatisticsDAO statisticsDAO = new StatisticsDAO();

    public List<StudentGpaStats> findStudentGpa() throws SQLException {
        List<StudentGpaStats> rows = statisticsDAO.findStudentGpa();
        List<StudentGpaStats> result = new ArrayList<>();

        for (StudentGpaStats row : rows) {
            result.add(new StudentGpaStats(
                    row.getStudentId(),
                    row.getStudentCode(),
                    row.getStudentName(),
                    row.getDepartmentName(),
                    row.getGpa(),
                    classify(row.getGpa())
            ));
        }

        return result;
    }

    private String classify(BigDecimal gpa) {
        if (gpa == null) return "Chưa có điểm";
        if (gpa.compareTo(new BigDecimal("5.00")) < 0) return "Yếu";
        if (gpa.compareTo(new BigDecimal("6.50")) < 0) return "Trung bình";
        if (gpa.compareTo(new BigDecimal("8.00")) < 0) return "Khá";
        if (gpa.compareTo(new BigDecimal("9.00")) < 0) return "Giỏi";
        return "Xuất sắc";
    }
}