package org.example.service;
//kiểm tra dữ liệu cơ bản trước khi gọi DAO:

import org.example.exception.StudentException.StudentIdValidationException;
import org.example.exception.StudentException.StudentBaseException;

import org.example.model.Department;
import org.example.dao.StudentDAO;
import org.example.model.Student;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.sql.SQLException;
import java.util.List;
public class StudentService {
    private final StudentDAO studentDAO = new StudentDAO();

    public List<Student> findAll() throws SQLException {
        return studentDAO.findAll();
    }

    // Tìm kiếm sinh viên theo mã hoặc tên
    public List<Student> search(String keyword) throws SQLException {
        return studentDAO.search(keyword == null ? "" : keyword.trim());
    }
    // Thêm một sinh viên mới
    public void add(Student student) throws SQLException {
        validate(student);
        studentDAO.insert(student);
    }
    // Cập nhật thông tin sinh viên
    public void update(Student student) throws SQLException {
        validate(student);
        if (student.getStudentId() <= 0) {
            throw new StudentIdValidationException("ID sinh viên không hợp lệ.");
        }
        studentDAO.update(student);
    }
    // Xóa một sinh viên theo ID
    public void delete(int studentId) throws SQLException {
        if (studentId <= 0) {
            throw new StudentIdValidationException("ID sinh viên không hợp lệ.");
        }
        studentDAO.deleteById(studentId);
    }

    // Tìm kiếm sinh viên theo ID
    public Student findById(int studentId) throws SQLException {
        return studentDAO.findById(studentId);
    }
    // Hàm kiểm tra dữ liệu sinh viên trước khi thêm hoặc sửa
    private void validate(Student student) {
        if (student == null) {
            throw new StudentBaseException("Thông tin sinh viên không được để trống.");
        }
        if (student.getStudentCode() == null || student.getStudentCode().isBlank()) {
            throw new StudentBaseException("Mã sinh viên không được để trống.");
        }
        if (student.getFullName() == null || student.getFullName().isBlank()) {
            throw new StudentBaseException("Họ tên không được để trống.");
        }

        String dob = student.getDateOfBirth();
        if (dob != null && !dob.isBlank()) {
            try {
                java.time.LocalDate.parse(dob);
            } catch (java.time.format.DateTimeParseException e) {
                throw new StudentBaseException(
                        "Ngày sinh phải theo định dạng yyyy-MM-dd."
                );
            }
        }
    }
    //Lấy tất cả các khoa từ database
    public List<Department> findAllDepartments() throws SQLException {
        return studentDAO.findAllDepartments();
    }

    // Xuất danh sách sinh viên ra file CSV
    public void exportCsv(Path file) throws SQLException, IOException {
        try (BufferedWriter writer =
                     Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("student_code,full_name,date_of_birth,gender,email,phone,department_id");
            writer.newLine();

            for (Student student : findAll()) {
                writer.write(csv(student.getStudentCode()) + ","
                        + csv(student.getFullName()) + ","
                        + csv(student.getDateOfBirth()) + ","
                        + csv(student.getGender()) + ","
                        + csv(student.getEmail()) + ","
                        + csv(student.getPhone()) + ","
                        + (student.getDepartmentId() == null
                        ? ""
                        : student.getDepartmentId()));
                writer.newLine();
            }
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

}
