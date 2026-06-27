package com.payroll.EmployeePayrollSystem.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    private String department;

    private double basicSalary;

    private int attendanceDays;

    private double totalSalary;

    public double getBasicSalary() {
    return basicSalary;}
    @Transient
    private long presentDays;

    @Transient
    private double payableSalary;
}