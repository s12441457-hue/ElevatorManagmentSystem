package com.mycompany.elevatormanagmentsystem.dao;

import com.mycompany.elevatormanagmentsystem.db.DBConnection;
import com.mycompany.elevatormanagmentsystem.model.Employee;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public boolean addEmployee(Employee employee) throws SQLException {
        String sql = "INSERT INTO employees "
                + "(employeeid, firstname, middlename, lastname, city, street, "
                + "ssn, jobtitle, salary, phone, email, hiredate, "
                + "insurancepolicyno, insurancecompany, supervisorid) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindEmployeeParams(ps, employee, false);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET "
                + "firstname = ?, middlename = ?, lastname = ?, "
                + "city = ?, street = ?, ssn = ?, jobtitle = ?, "
                + "salary = ?, phone = ?, email = ?, hiredate = ?, "
                + "insurancepolicyno = ?, insurancecompany = ?, "
                + "supervisorid = ? "
                + "WHERE employeeid = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindEmployeeParams(ps, employee, true);
            return ps.executeUpdate() > 0;
        }
    }

    private void bindEmployeeParams(PreparedStatement ps, Employee employee, boolean isUpdate) throws SQLException {
        int idx = 1;
        if (!isUpdate) {
            ps.setInt(idx++, employee.getEmployeeId());
        }

        ps.setString(idx++, employee.getFirstName());
        setNullableString(ps, idx++, employee.getMiddleName());
        ps.setString(idx++, employee.getLastName());
        setNullableString(ps, idx++, employee.getCity());
        setNullableString(ps, idx++, employee.getStreet());
        ps.setString(idx++, employee.getSsn());
        ps.setString(idx++, employee.getJobTitle());
        ps.setBigDecimal(idx++, employee.getSalary());
        ps.setString(idx++, employee.getPhone());
        setNullableString(ps, idx++, employee.getEmail());

        if (employee.getHireDate() == null) {
            ps.setNull(idx++, Types.DATE);
        } else {
            ps.setDate(idx++, Date.valueOf(employee.getHireDate()));
        }

        setNullableString(ps, idx++, employee.getInsurancePolicyNo());
        setNullableString(ps, idx++, employee.getInsuranceCompany());

        if (employee.getSupervisorId() == null) {
            ps.setNull(idx++, Types.INTEGER);
        } else {
            ps.setInt(idx++, employee.getSupervisorId());
        }

        if (isUpdate) {
            ps.setInt(idx, employee.getEmployeeId());
        }
    }

    private void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employeeid = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            return ps.executeUpdate() > 0;
        }
    }

    public Employee getEmployeeById(int employeeId) throws SQLException {
        String sql = "SELECT * FROM employees WHERE employeeid = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEmployee(rs);
                }
            }
        }
        return null;
    }

    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT * FROM employees ORDER BY employeeid";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        }
        return employees;
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        Employee employee = new Employee();

        employee.setEmployeeId(rs.getInt("employeeid"));
        employee.setFirstName(rs.getString("firstname"));
        employee.setMiddleName(rs.getString("middlename"));
        employee.setLastName(rs.getString("lastname"));
        employee.setCity(rs.getString("city"));
        employee.setStreet(rs.getString("street"));
        employee.setSsn(rs.getString("ssn"));
        employee.setJobTitle(rs.getString("jobtitle"));
        employee.setSalary(rs.getBigDecimal("salary"));
        employee.setPhone(rs.getString("phone"));
        employee.setEmail(rs.getString("email"));

        Date hireDate = rs.getDate("hiredate");
        if (hireDate != null) {
            employee.setHireDate(hireDate.toLocalDate());
        }

        employee.setInsurancePolicyNo(rs.getString("insurancepolicyno"));
        employee.setInsuranceCompany(rs.getString("insurancecompany"));

        int supervisorId = rs.getInt("supervisorid");
        if (rs.wasNull()) {
            employee.setSupervisorId(null);
        } else {
            employee.setSupervisorId(supervisorId);
        }

        return employee;
    }
    public int getNextEmployeeId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(EmployeeID), 0) + 1 FROM Employees";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 1;
    }
}