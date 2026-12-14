package org.example.ui;

import org.example.exception.GradeValidationException;
import org.example.model.Grade;
import org.example.model.Student;
import org.example.model.Subject;
import org.example.service.GradeService;
import org.example.service.StudentService;
import org.example.service.SubjectService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public interface addGrade  {
    public StudentService studentService = new StudentService();
    public SubjectService subjectService = new SubjectService();
    default void addGrade(Component parent, GradeService gradeService, Runnable onSaved) {
        JComboBox<Student> studentBox = new JComboBox<>();
        JComboBox<Subject> subjectBox = new JComboBox<>();
        JTextField semesterField = new JTextField("1");
        JTextField yearField = new JTextField();
        JTextField scoreField = new JTextField();

        try {
            for (Student student : studentService.findAll()) {
                studentBox.addItem(student);
            }
            for (Subject subject : subjectService.findAllSubjects()) {
                subjectBox.addItem(subject);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    parent, "Không tải được sinh viên/môn học: " + e.getMessage(),
                    "Lỗi database", JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Sinh viên:"));
        form.add(studentBox);
        form.add(new JLabel("Môn học:"));
        form.add(subjectBox);
        form.add(new JLabel("Học kỳ:"));
        form.add(semesterField);
        form.add(new JLabel("Năm học (vd 2026-2027):"));
        form.add(yearField);
        form.add(new JLabel("Điểm (0-10):"));
        form.add(scoreField);

        int result = JOptionPane.showConfirmDialog(
                parent, form, "Thêm điểm", JOptionPane.OK_CANCEL_OPTION
        );
        if (result != JOptionPane.OK_OPTION) return;

        try {
            Student student = (Student) studentBox.getSelectedItem();
            Subject subject = (Subject) subjectBox.getSelectedItem();

            if (student == null || subject == null) {
                throw new IllegalArgumentException("Chọn sinh viên và môn học.");
            }

            String scoreText = scoreField.getText().trim();
            BigDecimal score = scoreText.isEmpty() ? null : new BigDecimal(scoreText);

            Grade grade = new Grade(
                    0,
                    student.getStudentId(),
                    subject.getSubjectId(),
                    semesterField.getText().trim(),
                    yearField.getText().trim(),
                    score
            );

            gradeService.add(grade);
            if (onSaved != null) {
                onSaved.run();
            }
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    parent, e.getMessage(), "Không thêm được điểm",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (GradeValidationException e) {
            JOptionPane.showMessageDialog(
                    parent, e.getMessage(), "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}