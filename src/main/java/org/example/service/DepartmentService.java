package org.example.service;

import org.example.dao.DepartmentDAO;
import org.example.model.Department;

import java.sql.SQLException;
import java.util.List;

public class DepartmentService {
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public List<Department> findAllDepartments() throws SQLException {
        return departmentDAO.findAll();
    }
}