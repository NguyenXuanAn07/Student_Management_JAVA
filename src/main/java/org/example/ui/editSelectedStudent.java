package org.example.ui;

import org.example.exception.StudentValidationException;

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

    private void showStudentForm(MainFrame frame, Student original) {
        JTextField codeField = new JTextField(original.getStudentCode());
        JTextField nameField = new JTextField(original.getFullName());
        JTextField dobField = new JTextField(
                original.getDateOfBirth() == null ? "" : original.getDateOfBirth()
        );
        JComboBox<String> genderField =
                new JComboBox<>(new String[]{"", "Nam", "Nữ", "Khác"});
        genderField.setSelectedItem(
                original.getGender() == null ? "" : original.getGender()
        );
        JTextField emailField = new JTextField(
                original.getEmail() == null ? "" : original.getEmail()
        );
        JTextField phoneField = new JTextField(
                original.getPhone() == null ? "" : original.getPhone()
        );
        JComboBox<String> departmentField =
                new JComboBox<>(new String[]{"", "1", "2"});

        if (original.getDepartmentId() != null) {
            departmentField.setSelectedItem(original.getDepartmentId().toString());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Mã sinh viên:"));
        form.add(codeField);
        form.add(new JLabel("Họ tên:"));
        form.add(nameField);
        form.add(new JLabel("Ngày sinh (yyyy-MM-dd):"));
        form.add(dobField);
        form.add(new JLabel("Giới tính:"));
        form.add(genderField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Điện thoại:"));
        form.add(phoneField);
        form.add(new JLabel("Mã khoa (ID số):"));
        form.add(new JLabel("Mã khoa (ID):"));
        form.add(departmentField);

        int result = JOptionPane.showConfirmDialog(
                frame, form, "Sửa sinh viên", JOptionPane.OK_CANCEL_OPTION
        );
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String dob = dobField.getText().trim();
            String department = departmentField.getSelectedItem() == null ? "" : departmentField.getSelectedItem().toString().trim();
            String code = codeField.getText().trim();
            String name = nameField.getText().trim();

            if (code.isBlank() || name.isBlank()) {
                JOptionPane.showMessageDialog(
                        frame, "Mã sinh viên và họ tên không được để trống."
                );
                return;
            }

            Student updatedStu = new Student(
                    original.getStudentId(),
                    code,
                    name,
                    dob.isEmpty() ? null : dob,
                    genderField.getSelectedItem() == null
                            || genderField.getSelectedItem().toString().isBlank()
                            ? null
                            : genderField.getSelectedItem().toString(),
                    emptyToNull(emailField.getText()),
                    emptyToNull(phoneField.getText()),
                    department.isEmpty() ? null : Integer.valueOf(department)
            );

            frame.getStudentService().update(updatedStu);
            frame.loadStudents();

        } catch (StudentValidationException e) {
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

    private String emptyToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}