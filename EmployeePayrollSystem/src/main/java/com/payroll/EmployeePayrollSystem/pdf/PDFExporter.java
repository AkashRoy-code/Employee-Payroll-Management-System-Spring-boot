package com.payroll.EmployeePayrollSystem.pdf;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.payroll.EmployeePayrollSystem.entity.Employee;

import java.util.List;

public class PDFExporter {

    public void export(List<Employee> employees,
                       PdfPTable table) {

        for (Employee employee : employees) {

            table.addCell(String.valueOf(employee.getId()));
            table.addCell(employee.getName());
            table.addCell(employee.getDepartment());
            table.addCell(String.valueOf(employee.getBasicSalary()));
            table.addCell(String.valueOf(employee.getAttendanceDays()));
            table.addCell(String.valueOf(employee.getTotalSalary()));
        }
    }
}