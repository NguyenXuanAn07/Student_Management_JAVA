package org.example.ui;
import org.example.service.GradeService;
import org.example.service.StudentService;

import org.example.ui.panel.GradePanel;
import org.example.dao.StudentDAO;
import org.example.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

import org.example.ui.panel.StatisticsPanel;
import org.example.ui.panel.SubjectPanel;
import org.example.ui.panel.GradePanel;

import java.io.IOException;
import java.nio.file.Path;

public class MainFrame extends JFrame implements addStudent, editSelectedStudent, deleteSelectedStudent, exportStudents, importStudents{
    // Service để truy xuất dữ liệu sinh viên và điểm từ database
    private final StudentService studentService = new StudentService();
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
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Sinh viên", new JScrollPane(studentTable));
        tabs.addTab("Môn học", new SubjectPanel());
        tabs.addTab("Điểm", new GradePanel());
        tabs.addTab("Thống kê", new StatisticsPanel());
        add(tabs, BorderLayout.CENTER);

        loadStudents();
    }

    private JPanel createToolbar() {
        // Tạo panel chứa các nút và trường tìm kiếm
        //Tìm kiếm, tải lại
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Tìm kiếm");
        JButton reloadButton = new JButton("Tải lại");

        panel.add(new JLabel("Mã hoặc tên:"));
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(reloadButton);

        searchButton.addActionListener(e -> searchStudents());
        reloadButton.addActionListener(e -> loadStudents());

        // Thêm nút thêm sinh viên
        JButton addButton = new JButton("Thêm sinh viên");
        panel.add(addButton);
        addButton.addActionListener(e -> addStudent(this));  //interface addStudent

        //Thêm nút update sinh viên
        JButton editButton = new JButton("Sửa sinh viên");
        panel.add(editButton);
        editButton.addActionListener(e -> editSelectedStudent(this)); //interface editSelectedStudent

        // Thêm nút xóa sinh viên
        JButton deleteButton = new JButton("Xóa sinh viên");
        panel.add(deleteButton);
        deleteButton.addActionListener(e -> deleteSelectedStudent(this));

        // Thêm nút xuất CSV
        JButton exportButton = new JButton("Xuất CSV");
        panel.add(exportButton);
        exportButton.addActionListener(e -> exportStudents(this, studentService));

        // Thêm nút nhập CSV
        JButton importButton = new JButton("Nhập CSV");
        panel.add(importButton);
        importButton.addActionListener(
                e -> importStudents(this, studentService)
        );

        return panel;

    }

    //Hàm load danh sách sinh viên
    void loadStudents() {
        try {
            showStudents(studentService.findAll());
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }
    //Hàm tìm sinh viên
    private void searchStudents() {
        try {
            showStudents(studentService.search(searchField.getText()));
        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Getter methods for accessing private fields from other classes
    JTable getStudentTable() {
        return studentTable;
    }

    DefaultTableModel getTableModel() {
        return tableModel;
    }

    StudentService getStudentService() {
        return studentService;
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

    public void showDatabaseError(SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Lỗi database",
                JOptionPane.ERROR_MESSAGE
        );
    }
}