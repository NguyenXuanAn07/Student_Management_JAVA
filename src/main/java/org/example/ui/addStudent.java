package org.example.ui;

import org.example.exception.StudentValidationException;

import org.example.model.Student;

import org.example.model.Department;
import java.util.List;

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
        JComboBox<Department> departmentBox = new JComboBox<>();

        // Tải khoa từ database để người dùng chọn theo tên.
        departmentBox.addItem(null);
        try {
            for (Department department
                    : frame.getStudentService().findAllDepartments()) {
                departmentBox.addItem(department);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Không tải được danh sách khoa: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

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
        form.add(departmentBox);

        int result = JOptionPane.showConfirmDialog(
                frame, form, "Thêm sinh viên", JOptionPane.OK_CANCEL_OPTION
        );
        if (result != JOptionPane.OK_OPTION) return;

        try{
            String dob = dobField.getText().trim();
            Department selectedDepartment = (Department) departmentBox.getSelectedItem();
            Integer departmentId = selectedDepartment != null ? selectedDepartment.getDepartmentId() : null;

            Student student = new Student(
                    0,
                    codeField.getText().trim(),
                    nameField.getText().trim(),
                    emptyToNull(dobField.getText()),
                    genderField.getSelectedItem() == null
                            || genderField.getSelectedItem().toString().isBlank()
                            ? null
                            : genderField.getSelectedItem().toString(),
                    emptyToNull(emailField.getText()),
                    emptyToNull(phoneField.getText()),
                    departmentId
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
    // Hàm tiện ích để chuyển chuỗi rỗng thành null
    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
