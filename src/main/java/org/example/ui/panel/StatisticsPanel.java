package org.example.ui.panel;

import org.example.model.StudentGpaStats;
import org.example.service.StatisticsService;
import org.example.ui.exportStudents;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class StatisticsPanel extends JPanel implements exportStudents {
    private final StatisticsService statisticsService = new StatisticsService();
    // Bộ lọc xếp loại GPA
    private final JComboBox<String> ratingFilter = new JComboBox<>(
            new String[]{
                    "Tất cả",
                    "Chưa có điểm",
                    "Yếu",
                    "Trung bình",
                    "Khá",
                    "Giỏi",
                    "Xuất sắc"
            }
    );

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

        toolbar.add(new JLabel("Lọc xếp loại:"));
        toolbar.add(ratingFilter);
        toolbar.add(refreshButton);

        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        // Thêm sự kiện cho nút tải thống kê và bộ lọc xếp loại
        refreshButton.addActionListener(e -> loadStatistics());
        ratingFilter.addActionListener(e -> loadStatistics());
        loadStatistics();
    }

    private void loadStatistics() {
        try {
            model.setRowCount(0);
            String selectedRating = (String) ratingFilter.getSelectedItem();

            for (StudentGpaStats row : statisticsService.findStudentGpa()) {
                if (selectedRating != null
                        && !selectedRating.equals("Tất cả")
                        && !selectedRating.equals(row.getRating())) {
                    continue;
                }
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