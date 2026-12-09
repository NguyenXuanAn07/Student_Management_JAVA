//MÀN HÌNH HIEENR THỊ DANH SACH SINH VIÊN VÀ CÁC CHỨC NĂNG THÊM, SỬA, XÓA SINH VIÊN VÀ THÊM ĐIỂM
package org.example.ui.panel;

import org.example.model.Grade;
import org.example.service.GradeService;
import org.example.ui.addGrade;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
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

    public GradePanel() {
        setLayout(new BorderLayout(8, 8));
        JButton addButton = new JButton("Thêm điểm");
        add(addButton, BorderLayout.NORTH);
        addButton.addActionListener(e ->
                addGrade(this, gradeService, this::loadGrades)
        );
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
}