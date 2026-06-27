package com.payroll.EmployeePayrollSystem.excel;
import com.payroll.EmployeePayrollSystem.entity.Employee;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.List;

public class ExcelExporter {

    public Workbook export(List<Employee> employees){

        Workbook workbook = new XSSFWorkbook();

        Sheet sheet =
                workbook.createSheet("Employees");

        // Header row
        Row headerRow = sheet.createRow(0);

        headerRow.createCell(0).setCellValue("ID");
        headerRow.createCell(1).setCellValue("Name");
        headerRow.createCell(2).setCellValue("Department");
        headerRow.createCell(3).setCellValue("Basic Salary");
        headerRow.createCell(4).setCellValue("Attendance Days");
        headerRow.createCell(5).setCellValue("Total Salary");

        int rowNum = 1;

        for(Employee employee : employees){

            Row row = sheet.createRow(rowNum++);

            row.createCell(0)
                    .setCellValue(employee.getId());

            row.createCell(1)
                    .setCellValue(employee.getName());

            row.createCell(2)
                    .setCellValue(employee.getDepartment());

            row.createCell(3)
                    .setCellValue(employee.getBasicSalary());

            row.createCell(4)
                    .setCellValue(employee.getAttendanceDays());

            row.createCell(5)
                    .setCellValue(employee.getTotalSalary());
        }

        return workbook;
    }
}