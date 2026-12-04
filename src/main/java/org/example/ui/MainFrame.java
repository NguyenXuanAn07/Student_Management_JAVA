package org.example.ui;

import org.example.dao.StudentDAO;
import org.example.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
    private final StudentDAO studentDAO = new StudentDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Email", "Điện thoại", "Mã khoa"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable studentTable = new JTable(tableModel);
    private final JTextField searchField = new JTextField(24);

    public MainFrame() {
        super("Quản lý sinh viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        add(createToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        loadStudents();
    }

    private JPanel createToolbar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Tìm kiếm");
        JButton reloadButton = new JButton("Tải lại");

        panel.add(new JLabel("Mã hoặc tên:"));
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(reloadButton);

        searchButton.addActionListener(e -> searchStudents());
        reloadButton.addActionListener(e -> loadStudents());

        return panel;
    }

    private void loadStudents() {
        try {
            showStudents(studentDAO.findAll());
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void searchStudents() {
        try {
            showStudents(studentDAO.search(searchField.getText()));
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    private void showStudents(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.getStudentId(),
                    student.getStudentCode(),
                    student.getFullName(),
                    student.getDateOfBirth(),
                    student.getGender(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getDepartmentId()
            });
        }
    }

    private void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Lỗi database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}