package org.example;

import org.example.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // 1. Kiểm tra kết nối database trước khi mở UI
        DatabaseConfig.testConnection();

        // 2. Mở cửa sổ chính trên EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}