package com.payroll.EmployeePayrollSystem.service;
import com.payroll.EmployeePayrollSystem.entity.Employee;
import com.payroll.EmployeePayrollSystem.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.payroll.EmployeePayrollSystem.entity.Attendance;
import java.util.List;


@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository repository;

    public Attendance saveAttendance(
            Attendance attendance){

        return repository.save(attendance);
    }

    public List<Attendance> getAllAttendance(){

        return repository.findAll();
    }

    @Autowired
    private AttendanceRepository attendanceRepository;

    public double calculateSalary(Employee employee) {

        long presentDays =
                attendanceRepository
                        .countByEmployeeAndStatus(
                                employee,
                                "Present");

        double dailySalary =
                employee.getBasicSalary() / 30;

        return dailySalary * presentDays;
    }
}
