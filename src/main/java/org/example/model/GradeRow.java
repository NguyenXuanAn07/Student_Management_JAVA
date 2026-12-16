package org.example.model;

import java.math.BigDecimal;

public class GradeRow {
    private final int gradeId;
    private final String studentCode;
    private final String studentName;
    private final String subjectCode;
    private final String subjectName;
    private final String semester;
    private final String academicYear;
    private final BigDecimal score;

    public GradeRow(
            int gradeId,
            String studentCode,
            String studentName,
            String subjectCode,
            String subjectName,
            String semester,
            String academicYear,
            BigDecimal score
    ) {
        this.gradeId = gradeId;
        this.studentCode = studentCode;
        this.studentName = studentName;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.semester = semester;
        this.academicYear = academicYear;
        this.score = score;
    }

    public int getGradeId() { return gradeId; }
    public String getStudentCode() { return studentCode; }
    public String getStudentName() { return studentName; }
    public String getSubjectCode() { return subjectCode; }
    public String getSubjectName() { return subjectName; }
    public String getSemester() { return semester; }
    public String getAcademicYear() { return academicYear; }
    public BigDecimal getScore() { return score; }
}