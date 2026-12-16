package org.example.ui;

import org.example.exception.StudentException.StudentBaseException;
import org.example.model.Department;
import org.example.model.Student;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

interface editSelectedStudent {
    default void editSelectedStudent(MainFrame frame) {
        int selectedRow = frame.getStudentTable().getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Hãy chọn sinh viên cần sửa.");
            return;
        }

        int modelRow = frame.getStudentTable().convertRowIndexToModel(selectedRow);
        int studentId = (int) frame.getTableModel().getValueAt(modelRow, 0);

        try {
            Student student = frame.getStudentService().findById(studentId);

            if (student == null) {
                JOptionPane.showMessageDialog(frame, "Không tìm thấy sinh viên.");
                frame.loadStudents();
                return;
            }

            showStudentForm(frame, student);
        } catch (SQLException e) {
            frame.showDatabaseError(e);
        }
    }

    private void showStudentForm(MainFrame frame, Student original)
            throws SQLException {
        JTextField codeField = new JTextField(original.getStudentCode());
        JTextField nameField = new JTextField(original.getFullName());
        JTextField dobField = new JTextField(
                original.getDateOfBirth() == null ? "" : original.getDateOfBirth()
        );
        JComboBox<String> genderBox =
                new JComboBox<>(new String[]{"", "Nam", "Nữ", "Khác"});
        genderBox.setSelectedItem(
                original.getGender() == null ? "" : original.getGender()
        );

        JTextField emailField = new JTextField(
                original.getEmail() == null ? "" : original.getEmail()
        );
        JTextField phoneField = new JTextField(
                original.getPhone() == null ? "" : original.getPhone()
        );
        JComboBox<Department> departmentBox = new JComboBox<>();
        departmentBox.addItem(null);

        for (Department department
                : frame.getStudentService().findAllDepartments()) {
            departmentBox.addItem(department);

            if (original.getDepartmentId() != null
                    && department.getDepartmentId()
                    == original.getDepartmentId()) {
                departmentBox.setSelectedItem(department);
            }
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Mã sinh viên:"));
        form.add(codeField);
        form.add(new JLabel("Họ tên:"));
        form.add(nameField);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd):"));
        form.add(dobField);
        form.add(new JLabel("Giới tính:"));
        form.add(genderBox);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Điện thoại:"));
        form.add(phoneField);
        form.add(new JLabel("Khoa:"));
        form.add(departmentBox);

        int result = JOptionPane.showConfirmDialog(
                frame,
                form,
                "Sửa sinh viên",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        Department selectedDepartment =
                (Department) departmentBox.getSelectedItem();
        Integer departmentId = selectedDepartment == null
                ? null
                : selectedDepartment.getDepartmentId();

        Student updated = new Student(
                original.getStudentId(),
                codeField.getText().trim(),
                nameField.getText().trim(),
                emptyToNull(dobField.getText()),
                emptyToNull((String) genderBox.getSelectedItem()),
                emptyToNull(emailField.getText()),
                emptyToNull(phoneField.getText()),
                departmentId
        );

        try {
            frame.getStudentService().update(updated);
            frame.loadStudents();

            JOptionPane.showMessageDialog(frame, "Đã cập nhật sinh viên.");
        } catch (StudentBaseException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    e.getMessage(),
                    "Dữ liệu không hợp lệ",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Không sửa được sinh viên: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}