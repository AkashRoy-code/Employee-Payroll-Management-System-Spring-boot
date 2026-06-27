package com.payroll.EmployeePayrollSystem.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO {

    @NotBlank(message = "Name cannot be empty")
    private String name;

    @NotBlank(message = "Department cannot be empty")
    private String department;

    @Min(value = 1000, message = "Salary must be at least 1000")
    private double basicSalary;

    @Min(value = 1, message = "Attendance days must be at least 1")
    @Max(value = 31, message = "Attendance days cannot exceed 31")
    private int attendanceDays;

}