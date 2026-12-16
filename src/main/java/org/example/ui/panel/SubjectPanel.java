package org.example.ui.panel;

import org.example.model.Subject;
import org.example.service.SubjectService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class SubjectPanel extends JPanel {
    private final SubjectService subjectService = new SubjectService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Mã môn", "Tên môn", "Số tín chỉ"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable subjectTable = new JTable(model);

    public SubjectPanel() {
        setLayout(new BorderLayout(8, 8));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Thêm môn");
        JButton searchButton = new JButton("Tìm theo ID");
        JButton editButton = new JButton("Sửa môn");
        JButton deleteButton = new JButton("Xóa môn");
        JButton refreshButton = new JButton("Tải lại");

        toolbar.add(addButton);
        toolbar.add(searchButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(refreshButton);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(subjectTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addSubject());
        searchButton.addActionListener(e -> searchSubjectById());
        editButton.addActionListener(e -> editSelectedSubject());
        deleteButton.addActionListener(e -> deleteSelectedSubject());
        refreshButton.addActionListener(e -> loadSubjects());

        loadSubjects();
    }

    // Load danh sách môn học từ database và hiển thị lên bảng
    private void loadSubjects() {
        try {
            model.setRowCount(0);

            for (Subject subject : subjectService.findAllSubjects()) {
                model.addRow(new Object[]{
                        subject.getSubjectId(),
                        subject.getSubjectCode(),
                        subject.getSubjectName(),
                        subject.getCredits()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được danh sách môn học: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Thêm môn học mới
    private void addSubject() {
        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField creditsField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Mã môn:"));
        form.add(codeField);
        form.add(new JLabel("Tên môn:"));
        form.add(nameField);
        form.add(new JLabel("Số tín chỉ:"));
        form.add(creditsField);

        int choice = JOptionPane.showConfirmDialog(
                this, form, "Thêm môn học", JOptionPane.OK_CANCEL_OPTION
        );
        if (choice != JOptionPane.OK_OPTION) return;

        try {
            Subject subject = new Subject(
                    0,
                    codeField.getText().trim(),
                    nameField.getText().trim(),
                    Integer.parseInt(creditsField.getText().trim())
            );

            subjectService.add(subject);
            loadSubjects();
        } catch (NumberFormatException e) {
            showError("Số tín chỉ phải là số nguyên.");
        } catch (SQLException | IllegalArgumentException e) {
            showError("Không thêm được môn học: " + e.getMessage());
        }
    }

    // Tim kiếm môn học theo ID
    private void searchSubjectById() {
        String input = JOptionPane.showInputDialog(this, "Nhập ID môn học cần tìm:");
        if (input == null || input.isBlank()) {
            return;
        }
        try {
            int subjectId = Integer.parseInt(input.trim());
            Subject subject = subjectService.findById(subjectId);
            if (subject != null) {
                model.setRowCount(0);
                model.addRow(new Object[]{
                        subject.getSubjectId(),
                        subject.getSubjectCode(),
                        subject.getSubjectName(),
                        subject.getCredits()
                });
            } else {
                showError("Không tìm thấy môn học với ID: " + subjectId);
            }
        } catch (NumberFormatException e) {
            showError("ID môn học phải là số nguyên.");
        } catch (SQLException e) {
            showError("Lỗi database: " + e.getMessage());
        }
    }

    // Sửa thông tin môn học đã chọn
    private void editSelectedSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Hãy chọn một môn học để sửa.");
            return;
        }

        int subjectId = (int) model.getValueAt(selectedRow, 0);
        try {
            Subject subject = subjectService.findById(subjectId);
            if (subject == null) {
                showError("Không tìm thấy môn học với ID: " + subjectId);
                return;
            }

            JTextField codeField = new JTextField(subject.getSubjectCode());
            JTextField nameField = new JTextField(subject.getSubjectName());
            JTextField creditsField = new JTextField(String.valueOf(subject.getCredits()));

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Mã môn:"));
            form.add(codeField);
            form.add(new JLabel("Tên môn:"));
            form.add(nameField);
            form.add(new JLabel("Số tín chỉ:"));
            form.add(creditsField);

            int choice = JOptionPane.showConfirmDialog(
                    this, form, "Sửa môn học", JOptionPane.OK_CANCEL_OPTION
            );
            if (choice != JOptionPane.OK_OPTION) return;

            Subject updatedSubject = new Subject(
                    subjectId,
                    codeField.getText().trim(),
                    nameField.getText().trim(),
                    Integer.parseInt(creditsField.getText().trim())
            );

            subjectService.update(updatedSubject);
            loadSubjects();
        } catch (NumberFormatException e) {
            showError("Số tín chỉ phải là số nguyên.");
        } catch (SQLException | IllegalArgumentException e) {
            showError("Không sửa được môn học: " + e.getMessage());
        }
    }

    // Xóa môn học đã chọn
    private void deleteSelectedSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Hãy chọn một môn học để xóa.");
            return;
        }

        int subjectId = (int) model.getValueAt(selectedRow, 0);
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa môn học này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (choice != JOptionPane.YES_OPTION) return;

        try {
            subjectService.delete(subjectId);
            loadSubjects();
        } catch (SQLException e) {
            showError("Không xóa được môn học: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Lỗi", JOptionPane.ERROR_MESSAGE
        );
    }
}