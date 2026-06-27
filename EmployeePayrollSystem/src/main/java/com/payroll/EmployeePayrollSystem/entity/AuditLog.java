package com.payroll.EmployeePayrollSystem.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor


@Entity
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String action;

    private String employeeName;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    private LocalDateTime timestamp;



    public AuditLog(
            String username,
            String action,
            String employeeName,
            LocalDateTime timestamp) {

        this.username = username;
        this.action = action;
        this.employeeName = employeeName;
        this.timestamp = timestamp;
    }

    // Generate Getters and Setters
}