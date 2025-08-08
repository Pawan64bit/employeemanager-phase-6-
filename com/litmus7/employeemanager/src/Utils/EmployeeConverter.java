
package com.litmus7.employeemanager.src.Utils;

import java.time.LocalDate;

import com.litmus7.employeemanager.src.Models.Employee;

public class EmployeeConverter {

    public static Employee fromStringArray(String[] record) {
        return new Employee(
                Integer.parseInt(record[0]),
                record[1],
                record[2],
                record[3],
                record[4],
                record[5],
                Double.parseDouble(record[6]),
                LocalDate.parse(record[7])
        );
    }
}
