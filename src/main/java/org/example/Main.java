package org.example;
import org.example.dao.StudentDAO;
import org.example.model.Student;

import java.sql.SQLException;
import org.example.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Kiểm tra kết nối database trước khi mở UI
        DatabaseConfig.testConnection();

        try {
            StudentDAO studentDAO = new StudentDAO();
            // Lấy danh sách sinh viên từ database
            for (Student student : studentDAO.findAll()) {
                System.out.println(student.getStudentCode() + " - " +student.getFullName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // 2. Mở cửa sổ chính trên EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}