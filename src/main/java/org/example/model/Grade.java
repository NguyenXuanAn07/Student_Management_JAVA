package org.example.model;

import java.math.BigDecimal;

public class Grade {
    private int gradeId;
    private int studentId;
    private int subjectId;
    private String semester;
    private String academicYear;
    private BigDecimal score;

    public Grade() {
    }

    public Grade(int gradeId, int studentId, int subjectId,
                 String semester, String academicYear, BigDecimal score) {
        this.gradeId = gradeId;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.semester = semester;
        this.academicYear = academicYear;
        this.score = score;
    }

    public int getGradeId() { return gradeId; }
    public void setGradeId(int gradeId) { this.gradeId = gradeId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getSubjectId() { return subjectId; }
    public void setSubjectId(int subjectId) { this.subjectId = subjectId; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
}