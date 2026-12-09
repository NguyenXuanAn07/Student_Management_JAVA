package org.example.ui;

import org.example.exception.StudentValidationException;

import org.example.model.Student;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

interface addStudent  {
    default void addStudent(MainFrame frame) {
        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField dobField = new JTextField();
        JComboBox<String> genderField =
                new JComboBox<>(new String[]{"", "Nam", "Nữ", "Khác"});
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();
        JComboBox<String> departmentField =
                new JComboBox<>(new String[]{"", "1", "2"});

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Mã sinh viên:"));
        form.add(codeField);
        form.add(new JLabel("Họ tên:"));
        form.add(nameField);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd, có thể bỏ trống):"));
        form.add(dobField);
        form.add(new JLabel("Giới tính:"));
        form.add(genderField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Điện thoại:"));
        form.add(phoneField);
        form.add(new JLabel("Mã khoa (có thể bỏ trống):"));
        form.add(departmentField);

        int result = JOptionPane.showConfirmDialog(
                frame, form, "Thêm sinh viên", JOptionPane.OK_CANCEL_OPTION
        );
        if (result != JOptionPane.OK_OPTION) return;

        try{
            String dob = dobField.getText().trim();
            String departmentIdText = departmentField.getSelectedItem() == null ? "" : departmentField.getSelectedItem().toString().trim();

            Student student = new Student(
                    0,
                    codeField.getText().trim(),
                    nameField.getText().trim(),
                    dob.isEmpty() ? null : dob,
                    genderField.getSelectedItem() == null
                            || genderField.getSelectedItem().toString().isBlank()
                            ? null
                            : genderField.getSelectedItem().toString(),
                    emailField.getText().trim(),
                    phoneField.getText().trim(),
                    departmentField.getSelectedItem() == null
                            || departmentField.getSelectedItem().toString().isBlank()
                            ? null
                            : Integer.valueOf(departmentField.getSelectedItem().toString())
            );
            frame.getStudentService().add(student);
            frame.loadStudents();

            JOptionPane.showMessageDialog(frame, "Đã thêm sinh viên.");
            if (student.getStudentCode().isEmpty() || student.getFullName().isEmpty()) {
                JOptionPane.showMessageDialog(
                        frame,
                        "Mã sinh viên và Họ tên không được để trống.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );                return;
            }
        }catch (StudentValidationException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    e.getMessage(),
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Lỗi database: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
