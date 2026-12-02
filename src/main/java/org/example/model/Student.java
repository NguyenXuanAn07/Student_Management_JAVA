package org.example.model;

public class Student {
    private int studentId;
    private String studentCode;
    private String fullName;
    private String dateOfBirth; // Tạm dùng chuỗi định dạng yyyy-MM-dd
    private String gender;
    private String email;
    private String phone;
    private Integer departmentId;

    public Student(int studentId, String studentCode, String fullName,
                   String dateOfBirth, String gender, String email,
                   String phone, Integer departmentId) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.email = email;
        this.phone = phone;
        this.departmentId = departmentId;
    }
    public String getStudentCode() {
        return studentCode;
    }
    public String getFullName() {
        return fullName;
    }
    public int getStudentId() {
        return studentId;
    }
    public String getDateOfBirth() {
        return dateOfBirth;
    }
    public String getGender() {
        return gender;
    }
    public String getEmail() {
        return email;
    }
    public String getPhone() {
        return phone;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setGender(String gender) {
        this.gender = gender;
    }
    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }
    public Integer getDepartmentId() {
        return departmentId;
    }
    @Override
    public String toString() {
        return studentCode + " - " + fullName;
    }
}
