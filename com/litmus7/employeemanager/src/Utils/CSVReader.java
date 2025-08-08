package com.litmus7.employeemanager.src.Utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVReader {

    private static final Logger logger = Logger.getLogger(CSVReader.class.getName());

    public static List<String[]> readCSV(String filePath) {
        List<String[]> records = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            logger.info("Reading CSV from: " + filePath);
            br.readLine(); 
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length >= 8) {
                    records.add(values);
                } else {
                    logger.warning("Skipping row: insufficient data -> " + line);
                }
            }
            logger.info("CSV reading complete. Total valid records: " + records.size());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error reading CSV: " + e.getMessage(), e);
        }

        return records;
    }
}
