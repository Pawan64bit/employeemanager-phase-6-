package com.litmus7.employeemanager.src.DatabaseAccess;

import com.litmus7.employeemanager.src.Models.Employee;
import com.litmus7.employeemanager.src.Utils.DBConnection;
import com.litmus7.employeemanager.src.Exception.EmployeeException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EmployeeDAO {

    private static final Logger logger = LogManager.getLogger(EmployeeDAO.class);

    public boolean addEmployee(Employee emp) throws EmployeeException {
        String sql = "INSERT INTO employees (empId, firstname, lastname, email, phone, department, salary, joinDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, emp.getEmpId());
            stmt.setString(2, emp.getFirstName());
            stmt.setString(3, emp.getLastName());
            stmt.setString(4, emp.getEmail());
            stmt.setString(5, emp.getPhone());
            stmt.setString(6, emp.getDepartment());
            stmt.setDouble(7, emp.getSalary());
            stmt.setDate(8, Date.valueOf(emp.getJoinDate()));

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                logger.info("Inserted employee with ID: {}", emp.getEmpId());
                return true;
            } else {
                logger.warn("Failed to insert employee with ID: {}", emp.getEmpId());
                return false;
            }

        } catch (Exception e) {
            logger.error("Error inserting employee with ID {}: {}", emp.getEmpId(), e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }

    public boolean addEmployees(List<Employee> employees) throws EmployeeException {
        String sql = "INSERT INTO employees (empId, firstname, lastname, email, phone, department, salary, joinDate) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        int successCount = 0;
        int failureCount = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            for (Employee emp : employees) {
                stmt.setInt(1, emp.getEmpId());
                stmt.setString(2, emp.getFirstName());
                stmt.setString(3, emp.getLastName());
                stmt.setString(4, emp.getEmail());
                stmt.setString(5, emp.getPhone());
                stmt.setString(6, emp.getDepartment());
                stmt.setDouble(7, emp.getSalary());
                stmt.setDate(8, Date.valueOf(emp.getJoinDate()));

                stmt.addBatch();
            }
            int[] results = stmt.executeBatch();

            for (int i = 0; i < results.length; i++) {
                if (results[i] == Statement.EXECUTE_FAILED) {
                    failureCount++;
                    Employee failedEmp = employees.get(i);
                    logger.warn("Failed to insert employee with ID: {}", failedEmp.getEmpId());
                } else {
                    successCount++;
                }
            }

            logger.info("Batch insertion completed. Successes: {}, Failures: {}", successCount, failureCount);

            return successCount > 0;

        } catch (Exception e) {
            logger.error("Error during batch insert: {}", e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }

    public boolean transferEmployeesToDepartment(List<Integer> employeeIds, String department) throws EmployeeException {
        String sql = "UPDATE employees SET department=? WHERE empId=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            for (Integer empId : employeeIds) {
                stmt.setString(1, department);
                stmt.setInt(2, empId);
                stmt.addBatch();
            }

            int[] results = stmt.executeBatch();
            boolean hasFailure = false;

            for (int i = 0; i < results.length; i++) {
                if (results[i] == Statement.EXECUTE_FAILED) {
                    hasFailure = true;
                    logger.warn("Failed to transfer employee with ID: {}", employeeIds.get(i));
                } else {
                    logger.info("Successfully transferred employee with ID: {}", employeeIds.get(i));
                }
            }

            if (hasFailure) {
                con.rollback();
                logger.error("Transfer failed. Transaction rolled back.");
                return false;
            } else {
                con.commit();
                logger.info("All employees transferred successfully.");
                return true;
            }
        } catch (Exception e) {
            logger.error("Error during employee transfer: {}", e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }

    public boolean updateEmployee(Employee emp) throws EmployeeException {
        String query = "UPDATE employees SET firstname=?, lastname=?, email=?, phone=?, department=?, salary=?, joinDate=? WHERE empId=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, emp.getFirstName());
            ps.setString(2, emp.getLastName());
            ps.setString(3, emp.getEmail());
            ps.setString(4, emp.getPhone());
            ps.setString(5, emp.getDepartment());
            ps.setDouble(6, emp.getSalary());
            ps.setDate(7, Date.valueOf(emp.getJoinDate()));
            ps.setInt(8, emp.getEmpId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                logger.info("Updated employee with ID: {}", emp.getEmpId());
                return true;
            } else {
                logger.warn("No employee found to update with ID: {}", emp.getEmpId());
                return false;
            }

        } catch (Exception e) {
            logger.error("Error updating employee with ID {}: {}", emp.getEmpId(), e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }

    public boolean deleteEmployee(int empId) throws EmployeeException {
        String query = "DELETE FROM employees WHERE empId=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, empId);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                logger.info("Deleted employee with ID: {}", empId);
                return true;
            } else {
                logger.warn("No employee found to delete with ID: {}", empId);
                return false;
            }

        } catch (Exception e) {
            logger.error("Error deleting employee with ID {}: {}", empId, e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }

    public Employee getEmployeeById(int empId) throws EmployeeException {
        String query = "SELECT * FROM employees WHERE empId=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("empId"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("department"),
                        rs.getDouble("salary"),
                        rs.getDate("joinDate")
                );
                logger.info("Fetched employee with ID: {}", empId);
                return emp;
            } else {
                logger.warn("No employee found with ID: {}", empId);
                return null;
            }

        } catch (Exception e) {
            logger.error("Error fetching employee with ID {}: {}", empId, e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }

    public List<Employee> getAllEmployees() throws EmployeeException {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM employees";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("empId"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("department"),
                        rs.getDouble("salary"),
                        rs.getDate("joinDate")
                );
                employees.add(emp);
            }

            logger.info("Fetched {} employees", employees.size());
            return employees;

        } catch (Exception e) {
            logger.error("Error fetching all employees: {}", e.getMessage());
            throw new EmployeeException("SQL operation faced an error: " + e.getMessage());
        }
    }
}
