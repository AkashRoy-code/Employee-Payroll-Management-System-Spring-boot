package com.payroll.EmployeePayrollSystem.repository;

import com.payroll.EmployeePayrollSystem.entity.Attendance;
import com.payroll.EmployeePayrollSystem.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {
        List<Attendance> findByEmployee(Employee employee);
        long countByEmployeeAndStatus(
                Employee employee,
                String status);

}