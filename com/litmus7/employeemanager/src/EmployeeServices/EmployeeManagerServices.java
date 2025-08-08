package com.litmus7.employeemanager.src.EmployeeServices;

import com.litmus7.employeemanager.src.DatabaseAccess.EmployeeDAO;
import com.litmus7.employeemanager.src.Exception.EmployeeException;
import com.litmus7.employeemanager.src.Models.Employee;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EmployeeManagerServices {
    private static final Logger logger = LogManager.getLogger(EmployeeManagerServices.class);

    private final EmployeeDAO dao = new EmployeeDAO();

    public boolean insertEmployees(List<Employee> employees) throws EmployeeException {
        logger.info("Inserting {} employees", employees.size());
        boolean allSuccess = true;

        for (Employee emp : employees) {
            boolean result = dao.addEmployee(emp);
            if (!result) {
                logger.warn("Failed to insert employee with ID: {}", emp.getEmpId());
                allSuccess = false;
            } else {
                logger.debug("Inserted employee with ID: {}", emp.getEmpId());
            }
        }

        if (allSuccess) {
            logger.info("All employees inserted successfully.");
        } else {
            logger.warn("Some employees failed to insert.");
        }
        return allSuccess;
    }

    public boolean addEmployees(List<Employee> employees) throws EmployeeException {
        logger.info("Adding multiple employees, count: {}", employees.size());
        boolean result = dao.addEmployees(employees);
        if (!result) {
            logger.warn("Failed to add employees.");
        } else {
            logger.info("Employees added successfully.");
        }
        return result;
    }

    public boolean transferEmployeesToDepartment(List<Integer> employeeIds, String department) throws EmployeeException {
        logger.info("Transferring employees {} to department '{}'", employeeIds, department);
        boolean result = dao.transferEmployeesToDepartment(employeeIds, department);
        if (!result) {
            logger.warn("Failed to transfer employees to department: {}", department);
        } else {
            logger.info("Employees transferred to department '{}' successfully.", department);
        }
        return result;
    }

    public boolean updateEmployee(String[] record) throws EmployeeException {
        logger.info("Updating employee with record: {}", (Object) record);
        Employee emp = new Employee(record);
        boolean result = dao.updateEmployee(emp);
        if (!result) {
            logger.warn("Failed to update employee with ID: {}", emp.getEmpId());
        } else {
            logger.info("Employee with ID: {} updated successfully.", emp.getEmpId());
        }
        return result;
    }

    public boolean deleteEmployee(String empId) throws EmployeeException {
        logger.info("Deleting employee with ID: {}", empId);
        boolean result = dao.deleteEmployee(empId);
        if (!result) {
            logger.warn("Failed to delete employee with ID: {}", empId);
        } else {
            logger.info("Employee with ID: {} deleted successfully.", empId);
        }
        return result;
    }

    public Employee getEmployeeById(String empId) {
        logger.debug("Fetching employee with ID: {}", empId);
        return dao.getEmployeeById(empId);
    }

    public List<Employee> getAllEmployees() throws EmployeeException {
        logger.debug("Fetching all employees");
        return dao.getAllEmployees();
    }

    public boolean validateEmployeeData(String[] record) {
        logger.debug("Validating employee data: {}", (Object) record);
        try {
            if (record.length != 8) {
                logger.warn("Validation failed: incorrect number of fields (expected 8, got {})", record.length);
                return false;
            }
            Integer.parseInt(record[0]);
            Double.parseDouble(record[6]);
            java.sql.Date.valueOf(record[7]);

            logger.debug("Validation succeeded");
            return true;
        } catch (Exception e) {
            logger.warn("Validation failed due to exception: {}", e.getMessage());
            return false;
        }
    }
}
