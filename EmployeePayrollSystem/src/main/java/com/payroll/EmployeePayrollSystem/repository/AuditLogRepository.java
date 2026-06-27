package com.payroll.EmployeePayrollSystem.repository;

import com.payroll.EmployeePayrollSystem.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {
}