package org.example.ui;


import org.example.model.Student;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

interface deleteSelectedStudent {
    default void deleteSelectedStudent(MainFrame frame) {
        int selectedRow = frame.getStudentTable().getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Hãy chọn sinh viên cần xóa.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                frame,
                "Bạn có chắc muốn xóa sinh viên đang chọn không?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = frame.getStudentTable().convertRowIndexToModel(selectedRow);
        int studentId = (int) frame.getTableModel().getValueAt(modelRow, 0);

        try {
            frame.getStudentService().delete(studentId);
            frame.loadStudents();
            JOptionPane.showMessageDialog(frame, "Đã xóa sinh viên.");
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    frame,
                    "Không xóa được sinh viên.\n" + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
