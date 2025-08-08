package com.litmus7.employeemanager.src.Controller;

import com.litmus7.employeemanager.src.EmployeeServices.EmployeeManagerServices;
import com.litmus7.employeemanager.src.Models.Employee;
import com.litmus7.employeemanager.src.Utils.CSVReader;
import com.litmus7.employeemanager.src.Utils.EmployeeConverter;

import Exception.EmployeeException;

import com.litmus7.employeemanager.src.Response.Response;
import com.litmus7.employeemanager.src.Response.StatusCode;
import java.io.ObjectInputFilter;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EmployeeController {
    private static final Logger logger = LogManager.getLogger(EmployeeController.class);
    private final EmployeeManagerServices services = new EmployeeManagerServices();

    public Response<String> insertEmployees(String filePath) {

        logger.trace("Entering insertEmployees() with filePath: {}", filePath);

        List<String[]> rawData = CSVReader.readCSV(filePath);
        logger.debug("Returned records {}", rawData.size());

        List<Employee> employees = new ArrayList<>();

        for (String[] record : rawData) {
            if (services.validateEmployeeData(record)) {
                Employee emp = EmployeeConverter.fromStringArray(record);
                employees.add(emp);
                logger.debug("Validated and converted employee: {}", emp);
            } else {
                logger.warn("Validation failed for record: {}", (Object) record);
                return new Response<>(StatusCode.FAILURE, "Validation failed for some records.");
            }
        }

        try {
            boolean success = services.insertEmployees(employees);

            if (success) {
                logger.info("All employees inserted successfully.");
                return new Response<>(StatusCode.SUCCESS, "All employees inserted successfully.");
            } else {
                logger.warn("Some employees failed to insert.");
                return new Response<>(StatusCode.FAILURE, "Some employees failed to insert.");
            }
        } catch (EmployeeException e) {
            logger.error("Error occurred while inserting employees", e);
            return new Response<>(StatusCode.ERROR, "An error occurred: " + e.getMessage());
        }
    }

    public Response<String> addEmployees(List<Employee> employees) {
        logger.trace("Entering addEmployees() with {} employees", employees.size());
        boolean success = services.addEmployees(employees);
        if (success) {
            logger.info("Employees added successfully.");
            return new Response<>(StatusCode.SUCCESS, "Employees added successfully.");
        } else {
            logger.warn("Failed to add employees.");
            return new Response<>(StatusCode.FAILURE, "Failed to add employees.");
        }
    }

    public Response<String> transferEmployeesToDepartment(List<Integer> employeeIds, String department) {
        logger.trace("Entering transferEmployeesToDepartment() with {} employeeIds and department: {}", employeeIds.size(), department);
        boolean success = services.transferEmployeesToDepartment(employeeIds, department);
        if (success) {
            logger.info("Employees transferred to {} successfully.", department);
            return new Response<>(StatusCode.SUCCESS, "Employees transferred to " + department + " successfully.");
        } else {
            logger.warn("Failed to transfer employees to {}", department);
            return new Response<>(StatusCode.FAILURE, "Failed to transfer employees to " + department + ".");
        }
    }

    public Response<String> updateEmployee(String[] record){
        logger.trace("Entering updateEmployee() with record: {}", (Object) record);
        boolean success = services.updateEmployee(record);
        if (success) {
            logger.info("Employee updated successfully.");
            return new Response<>(StatusCode.SUCCESS, "Employee updated successfully.");
        } else {
            logger.warn("Employee update failed.");
            return new Response<>(StatusCode.FAILURE, "Employee update failed.");
        }
    }

    public Response<String> deleteEmployee(String empId){
        logger.trace("Entering deleteEmployee() with empId: {}", empId);
        boolean success = services.deleteEmployee(empId);
        if (success) {
            logger.info("Employee deleted successfully.");
            return new Response<>(StatusCode.SUCCESS, "Employee deleted successfully.");
        } else {
            logger.warn("Failed to delete employee.");
            return new Response<>(StatusCode.FAILURE, "Failed to delete employee.");
        }
    }

    public Response<Employee> getEmployeeById(String empId){
        logger.trace("Entering getEmployeeById() with empId: {}", empId);
        Employee emp = services.getEmployeeById(empId);
        if (emp != null) {
            logger.info("Employee found: {}", emp);
            return new Response<>(StatusCode.SUCCESS, "Employee found.", emp);
        } else {
            logger.warn("Employee not found with ID: {}", empId);
            return new Response<>(StatusCode.FAILURE, "Employee not found with ID: " + empId);
        }
    }

    public Response<List<Employee>> getAllEmployees() {
        logger.trace("Entering getAllEmployees()");
        List<Employee> employees = services.getAllEmployees();
        if (employees != null && !employees.isEmpty()) {
            logger.info("Fetched {} employees successfully.", employees.size());
            return new Response<>(StatusCode.SUCCESS, "Employee list fetched successfully.", employees);
        } else {
            logger.warn("No employees found.");
            return new Response<>(StatusCode.FAILURE, "No employees found.");
        }
    }
}
