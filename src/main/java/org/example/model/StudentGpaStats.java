package org.example.model;

import java.math.BigDecimal;

public class StudentGpaStats {
    private final int studentId;
    private final String studentCode;
    private final String studentName;
    private final String departmentName;
    private final BigDecimal gpa;
    private final String rating;

    public StudentGpaStats(
            int studentId,
            String studentCode,
            String studentName,
            String departmentName,
            BigDecimal gpa,
            String rating
    ) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.studentName = studentName;
        this.departmentName = departmentName;
        this.gpa = gpa;
        this.rating = rating;
    }

    public int getStudentId() { return studentId; }
    public String getStudentCode() { return studentCode; }
    public String getStudentName() { return studentName; }
    public String getDepartmentName() { return departmentName; }
    public BigDecimal getGpa() { return gpa; }
    public String getRating() { return rating; }
}