package org.example.ui;

import org.example.exception.GradeException.GradeBaseException;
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

public interface addGrade {
    default void addGrade(
            Component parent,
            GradeService gradeService,
            StudentService studentService,
            SubjectService subjectService,
            Runnable onSaved
    ) {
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
                    parent,
                    "Không tải được sinh viên hoặc môn học: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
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
        form.add(new JLabel("Năm học (ví dụ 2026-2027):"));
        form.add(yearField);
        form.add(new JLabel("Điểm (0-10, có thể để trống):"));
        form.add(scoreField);

        int result = JOptionPane.showConfirmDialog(
                parent,
                form,
                "Thêm điểm",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Student student = (Student) studentBox.getSelectedItem();
            Subject subject = (Subject) subjectBox.getSelectedItem();

            if (student == null || subject == null) {
                throw new IllegalArgumentException("Hãy chọn sinh viên và môn học.");
            }

            String scoreText = scoreField.getText().trim();
            BigDecimal score = scoreText.isEmpty()
                    ? null
                    : new BigDecimal(scoreText);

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

            JOptionPane.showMessageDialog(parent, "Đã thêm điểm.");
        } catch (GradeBaseException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    e.getMessage(),
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Kiểm tra dữ liệu nhập: " + e.getMessage(),
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Không thêm được điểm: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}