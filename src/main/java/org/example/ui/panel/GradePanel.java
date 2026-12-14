//MÀN HÌNH HIEENR THỊ DANH SACH SINH VIÊN VÀ CÁC CHỨC NĂNG THÊM, SỬA, XÓA SINH VIÊN VÀ THÊM ĐIỂM
package org.example.ui.panel;

import org.example.model.Grade;
import org.example.model.Student;
import org.example.model.Subject;
import org.example.service.GradeService;
import org.example.ui.addGrade;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class GradePanel extends JPanel implements addGrade {
    private final GradeService gradeService = new GradeService();

    // Model để hiển thị dữ liệu điểm trong bảng
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Mã sinh viên", "Mã môn", "Học kỳ", "Năm học", "Điểm"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable gradeTable = new JTable(model);
    public GradePanel() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Thêm điểm");
        JButton editButton = new JButton("Sửa điểm");
        JButton deleteButton = new JButton("Xóa điểm");

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);

        add(toolbar, BorderLayout.NORTH);

        addButton.addActionListener(e ->
                addGrade(this, gradeService, this::loadGrades)
        );
        editButton.addActionListener(e -> editSelectedGrade());
        deleteButton.addActionListener(e -> deleteSelectedGrade());
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        loadGrades();
    }

    void loadGrades() {
        try {
            model.setRowCount(0);
            for (Grade grade : gradeService.findAll()) {
                model.addRow(new Object[]{
                        grade.getGradeId(),
                        grade.getStudentId(),
                        grade.getSubjectId(),
                        grade.getSemester(),
                        grade.getAcademicYear(),
                        grade.getScore()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được danh sách điểm: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Xóa điểm được chọn trong bảng
    private void deleteSelectedGrade() {
        int selectedRow = gradeTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn dòng điểm cần xóa.");
            return;
        }

        int modelRow = gradeTable.convertRowIndexToModel(selectedRow);
        int gradeId = ((Number) model.getValueAt(modelRow, 0)).intValue();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc muốn xóa điểm này không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            gradeService.delete(gradeId);
            loadGrades();

            JOptionPane.showMessageDialog(this, "Đã xóa điểm.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không xóa được điểm: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Sửa điểm được chọn trong bảng
    private void editSelectedGrade() {
        int selectedRow = gradeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn dòng điểm cần sửa.");
            return;
        }

        int modelRow = gradeTable.convertRowIndexToModel(selectedRow);
        int gradeId = ((Number) model.getValueAt(modelRow, 0)).intValue();

        try {
            Grade original = (Grade) gradeService.findById(gradeId);
            if (original == null) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy bản ghi điểm.");
                loadGrades();
                return;
            }

            showEditForm(original);
        } catch (SQLException e) {
            showError("Không tải được điểm: " + e.getMessage());
        }
    }

    private void showEditForm(Grade original) throws SQLException {
        JComboBox<Student> studentBox = new JComboBox<>();
        JComboBox<Subject> subjectBox = new JComboBox<>();

        for (Student student : gradeService.findAllStudents()) {
            studentBox.addItem(student);
            if (student.getStudentId() == original.getStudentId()) {
                studentBox.setSelectedItem(student);
            }
        }

        for (Subject subject : gradeService.findAllSubjects()) {
            subjectBox.addItem(subject);
            if (subject.getSubjectId() == original.getSubjectId()) {
                subjectBox.setSelectedItem(subject);
            }
        }

        JTextField semesterField = new JTextField(original.getSemester());
        JTextField yearField = new JTextField(original.getAcademicYear());
        JTextField scoreField = new JTextField(
                original.getScore() == null ? "" : original.getScore().toPlainString()
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Sinh viên:"));
        form.add(studentBox);
        form.add(new JLabel("Môn học:"));
        form.add(subjectBox);
        form.add(new JLabel("Học kỳ:"));
        form.add(semesterField);
        form.add(new JLabel("Năm học:"));
        form.add(yearField);
        form.add(new JLabel("Điểm (0-10):"));
        form.add(scoreField);

        int result = JOptionPane.showConfirmDialog(
                this, form, "Sửa điểm", JOptionPane.OK_CANCEL_OPTION
        );
        if (result != JOptionPane.OK_OPTION) return;

        try {
            Student student = (Student) studentBox.getSelectedItem();
            Subject subject = (Subject) subjectBox.getSelectedItem();
            String scoreText = scoreField.getText().trim();

            Grade updated = new Grade(
                    original.getGradeId(),
                    student.getStudentId(),
                    subject.getSubjectId(),
                    semesterField.getText().trim(),
                    yearField.getText().trim(),
                    scoreText.isEmpty() ? null : new BigDecimal(scoreText)
            );

            gradeService.update(updated);
            loadGrades();
        } catch (SQLException | IllegalArgumentException | NullPointerException e) {
            showError("Không sửa được điểm. Kiểm tra dữ liệu nhập.\n" + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Lỗi", JOptionPane.ERROR_MESSAGE
        );
    }

}