package org.example.ui;

import org.example.service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

public interface exportStudents {
    default void exportStudents(Component parent, StudentService studentService) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu danh sách sinh viên");
        chooser.setSelectedFile(new File("students.csv"));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();

        try {
            studentService.exportCsv(path);
            JOptionPane.showMessageDialog(parent, "Đã xuất CSV.");
        } catch (SQLException | IOException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Xuất CSV thất bại: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}