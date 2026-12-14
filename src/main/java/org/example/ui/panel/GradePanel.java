package org.example.ui.panel;

import org.example.model.Grade;
import org.example.service.GradeService;
import org.example.service.StudentService;
import org.example.service.SubjectService;
import org.example.ui.addGrade;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class GradePanel extends JPanel implements addGrade {
    private final GradeService gradeService = new GradeService();
    private final StudentService studentService = new StudentService();
    private final SubjectService subjectService = new SubjectService();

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
        setLayout(new BorderLayout(8, 8));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Thêm điểm");
        JButton editButton = new JButton("Sửa điểm");
        JButton deleteButton = new JButton("Xóa điểm");

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(gradeTable), BorderLayout.CENTER);

        addButton.addActionListener(e ->
                addGrade(
                        this,
                        gradeService,
                        studentService,
                        subjectService,
                        this::loadGrades
                )
        );

        editButton.addActionListener(e -> editSelectedGrade());
        deleteButton.addActionListener(e -> deleteSelectedGrade());

        loadGrades();
    }

    private void loadGrades() {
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

    private void editSelectedGrade() {
        JOptionPane.showMessageDialog(
                this,
                "Chức năng sửa điểm sẽ được hoàn thiện ở bước tiếp theo."
        );
    }
}