package org.example.ui.panel;

import org.example.model.StudentGpaStats;
import org.example.service.StatisticsService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class StatisticsPanel extends JPanel {
    private final StatisticsService statisticsService = new StatisticsService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "ID", "Mã sinh viên", "Họ tên",
                    "Khoa", "GPA", "Xếp loại"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public StatisticsPanel() {
        setLayout(new BorderLayout(8, 8));

        JButton refreshButton = new JButton("Tải thống kê");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(refreshButton);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadStatistics());
        loadStatistics();
    }

    private void loadStatistics() {
        try {
            model.setRowCount(0);

            for (StudentGpaStats row : statisticsService.findStudentGpa()) {
                model.addRow(new Object[]{
                        row.getStudentId(),
                        row.getStudentCode(),
                        row.getStudentName(),
                        row.getDepartmentName() == null
                                ? "Chưa phân khoa"
                                : row.getDepartmentName(),
                        row.getGpa() == null ? "—" : row.getGpa(),
                        row.getRating()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được thống kê GPA: " + e.getMessage(),
                    "Lỗi database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}