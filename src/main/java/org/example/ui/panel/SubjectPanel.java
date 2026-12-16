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

    public SubjectPanel() {
        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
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

            subjectService.in(subject);
            loadSubjects();
        } catch (NumberFormatException e) {
            showError("Số tín chỉ phải là số nguyên.");
        } catch (SQLException | IllegalArgumentException e) {
            showError("Không thêm được môn học: " + e.getMessage());
        }
}