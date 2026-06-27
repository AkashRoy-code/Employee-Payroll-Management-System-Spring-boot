package com.payroll.EmployeePayrollSystem.entity;

import com.payroll.EmployeePayrollSystem.repository.AttendanceRepository;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


@Data
@NoArgsConstructor


@Entity
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate attendanceDate;

    private String status;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;


    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public Attendance(
            LocalDate attendanceDate,
            String status,
            Employee employee) {

        this.attendanceDate = attendanceDate;
        this.status = status;
        this.employee = employee;
    }


}