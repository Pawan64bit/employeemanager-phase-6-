package com.litmus7.employeemanager.src.Utils;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

public class DataValidator {

    private static final Logger logger = Logger.getLogger(DataValidator.class.getName());

    private static final List<String> VALID_DEPARTMENTS = Arrays.asList("cse", "mech", "civil", "ece");

    public static boolean isValidEmpId(String id) {
        try {
            int empId = Integer.parseInt(id.trim());
            return empId >= 100 && empId <= 999;
        } catch (NumberFormatException e) {
            logger.warning("Invalid empId: " + id);
            return false;
        }
    }

    public static boolean isValidName(String name) {
        return name != null && !name.matches(".*\\d.*");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10}");
    }

    public static boolean isValidDepartment(String dept) {
        return dept != null && VALID_DEPARTMENTS.contains(dept.trim().toLowerCase());
    }

    public static boolean isValidJoinDate(String date) {
        return date != null && date.matches("\\d{4}/\\d{2}/\\d{2}");
    }

    public static boolean isValidRecord(String[] record) {
        boolean isValid = record.length >= 8 &&
                isValidEmpId(record[0]) &&
                isValidName(record[1]) &&
                isValidName(record[2]) &&
                isValidPhone(record[4]) &&
                isValidDepartment(record[5]) &&
                isValidJoinDate(record[7]);

        if (!isValid) {
            logger.warning("Invalid record: " + Arrays.toString(record));
        }
        return isValid;
    }
}
