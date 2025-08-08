package com.litmus7.employeemanager.src.EmployeeManagerUi;

import com.litmus7.employeemanager.src.Controller.EmployeeController;
import com.litmus7.employeemanager.src.Exception.EmployeeException;
import com.litmus7.employeemanager.src.Models.Employee;
import com.litmus7.employeemanager.src.Response.Response;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException, FileNotFoundException, IOException, ClassNotFoundException, EmployeeException {
        EmployeeController controller = new EmployeeController();

        String filePath = "com/litmus7/employees.csv";


        Response<String> insertResponse = controller.insertEmployees(filePath);
        System.out.println(insertResponse.getMessage());

        
        List<Employee> employees = new ArrayList<>();
        employees.add(new Employee(104, "Nikhil", "Dev", "nikhildev@gmail.com", "1234567890", "Cse", 50000,"2023-01-01"));
        employees.add(new Employee(105, "Jane", "Doe", "janedoe@gmail.com","0987654321", "Sales", 60000,"2023-02-01"));
        employees.add(new Employee(106, "Alice", "Smith", "alicesmith@gmail.com", "1122334455", "Hr", 55000,"2023-03-01"));
        Response<String> addEmployeesResponse = controller.addEmployees(employees);


        List<Integer> employeeIds = List.of(104, 105, 106);
        Response<String> transferResponse = controller.transferEmployeesToDepartment(employeeIds, "Hr");
        System.out.println(transferResponse.getMessage());

        Response<String> deleteResponse = controller.deleteEmployee("101");
        System.out.println(deleteResponse.getMessage());

        String[] updatedEmployee ={
            "102",
            "Akhil",
            "Sharma",
            "akhil.sharma@example.com",
            "9876543210",
            "Cse",
            "65000",
            "2023/05/10"
        };

        Response<String> updateResponse = controller.updateEmployee(updatedEmployee);
        System.out.println(updateResponse.getMessage());

        // Fetch a specific employee by ID
        Response<Employee> employeeResponse = controller.getEmployeeById("102");
        if (employeeResponse.isSuccess()) {
            Employee emp = employeeResponse.getData();
            System.out.println("Employee Details:");
            System.out.println("ID: " + emp.getEmpId());
            System.out.println("Name: " + emp.getFirstName() + " " + emp.getLastName());
            System.out.println("Email: " + emp.getEmail());
            System.out.println("Phone: " + emp.getPhone());
            System.out.println("Dept: " + emp.getDepartment());
            System.out.println("Salary: " + emp.getSalary());
            System.out.println("Join Date: " + emp.getJoinDate());
        } else {
            System.out.println("Failed to fetch employee: " + employeeResponse.getMessage());
        }

        // Fetch all employees
        Response<List<Employee>> allEmployeesResponse = controller.getAllEmployees();

        if (allEmployeesResponse.isSuccess()) {
            System.out.println("\n--- All Employees ---");
            for (Employee emp : allEmployeesResponse.getData()) {
                System.out.println("ID: " + emp.getEmpId() +
                        ", Name: " + emp.getFirstName() + " " + emp.getLastName() +
                        ", Email: " + emp.getEmail() +
                        ", Phone: " + emp.getPhone() +
                        ", Dept: " + emp.getDepartment() +
                        ", Salary: " + emp.getSalary() +
                        ", Join Date: " + emp.getJoinDate());
            }
        } else {
            System.out.println(allEmployeesResponse.getMessage());
        }
    }
}
