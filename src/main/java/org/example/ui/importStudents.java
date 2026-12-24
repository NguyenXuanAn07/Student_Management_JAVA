package org.example.ui;

import org.example.model.Student;
import org.example.service.StudentService;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

public interface importStudents {
    default void importStudents(Component parent, StudentService studentService) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn file CSV sinh viên");

        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        int imported = 0;

        try (BufferedReader reader =
                     Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();

            if (header == null
                    // Kiểm tra header CSV có đúng định dạng yêu cầu không
                    || !header.replace("\uFEFF", "").trim()
                    .equalsIgnoreCase(
                            "student_code,full_name,date_of_birth,gender,email,phone,department_id"
                    )) {
                throw new IOException("Header CSV không đúng định dạng yêu cầu.");
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;

                String[] columns = line.split(",", -1);
                if (columns.length != 7) {
                    throw new IOException(
                            "Dòng " + lineNumber + " phải có đúng 7 cột."
                    );
                }

                String departmentText = columns[6].trim();
                Integer departmentId = departmentText.isEmpty()
                        ? null
                        : Integer.valueOf(departmentText);

                Student student = new Student(
                        0,
                        unquote(columns[0]),
                        unquote(columns[1]),
                        emptyToNull(unquote(columns[2])),
                        emptyToNull(unquote(columns[3])),
                        emptyToNull(unquote(columns[4])),
                        emptyToNull(unquote(columns[5])),
                        departmentId
                );

                studentService.add(student);
                imported++;
            }

            JOptionPane.showMessageDialog(
                    parent, "Đã nhập " + imported + " sinh viên."
            );

        } catch (SQLException | IOException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Nhập CSV thất bại sau " + imported
                            + " dòng.\n" + e.getMessage(),
                    "Lỗi nhập CSV",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Hàm loại bỏ dấu ngoặc kép ở đầu và cuối chuỗi, đồng thời thay thế các cặp dấu ngoặc kép bằng một dấu ngoặc kép
    private String unquote(String value) {
        String trimmed = value.trim();
        if (trimmed.length() >= 2
                && trimmed.startsWith("\"")
                && trimmed.endsWith("\"")) {
            return trimmed.substring(1, trimmed.length() - 1)
                    .replace("\"\"", "\"");
        }
        return trimmed;
    }

    // Hàm tiện ích để chuyển chuỗi rỗng thành null
    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}