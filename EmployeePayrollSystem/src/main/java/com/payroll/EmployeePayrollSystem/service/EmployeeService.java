package com.payroll.EmployeePayrollSystem.service;

import com.payroll.EmployeePayrollSystem.entity.Employee;
import com.payroll.EmployeePayrollSystem.repository.AttendanceRepository;
import com.payroll.EmployeePayrollSystem.repository.EmployeeRepository;
import com.payroll.EmployeePayrollSystem.exception.EmployeeNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalDateTime;
import com.payroll.EmployeePayrollSystem.repository.AuditLogRepository;
import com.payroll.EmployeePayrollSystem.entity.AuditLog;



@Service
public class EmployeeService {
    @Autowired
    private EmployeeRepository repository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    public Employee addEmployee(Employee employee){

        employee.setTotalSalary(
                employee.getAttendanceDays()*1000
        );

        String username =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        auditRepository.save(
                new AuditLog(
                        username,
                        "ADD",
                        employee.getName(),
                        LocalDateTime.now()
                )
        );

        return repository.save(employee);
    }

    public List<Employee> getAllEmployees(){

        return repository.findAll();
    }

    public Employee getEmployeeById(Long id){

        return repository.findById(id)
                .orElseThrow(
                        () -> new EmployeeNotFoundException(
                                "Employee with ID "
                                        + id
                                        + " not found"));
    }

    public void deleteEmployee(Long id){
        Employee employee =
                repository.findById(id).orElseThrow();

        String username =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        auditRepository.save(
                new AuditLog(
                        username,
                        "DELETE",
                        employee.getName(),
                        LocalDateTime.now()
                )
        );


        repository.deleteById(id);
    }
    public Employee updateEmployee(Long id, Employee employee) {

        Employee existingEmployee = repository.findById(id).orElse(null);

        if (existingEmployee != null) {

            existingEmployee.setName(employee.getName());
            existingEmployee.setDepartment(employee.getDepartment());
            existingEmployee.setBasicSalary(employee.getBasicSalary());
            existingEmployee.setAttendanceDays(employee.getAttendanceDays());

            double totalSalary = employee.getBasicSalary()
                    + (0.20 * employee.getBasicSalary())     // HRA
                    + (0.10 * employee.getBasicSalary())     // DA
                    - (0.12 * employee.getBasicSalary());    // PF

            existingEmployee.setTotalSalary(totalSalary);

            String username = SecurityContextHolder
                    .getContext()
                    .getAuthentication()
                    .getName();

            auditRepository.save(
                    new AuditLog(
                            username,
                            "UPDATE",
                            employee.getName(),
                            LocalDateTime.now()
                    )
            );

            return repository.save(existingEmployee);
        }

        return null;
    }
    public List<Employee> searchEmployee(String name) {

        return repository.findByName(name);
    }
    public List<Employee> getEmployeeByDepartment(String department){

        return repository.findByDepartment(department);

    }
    public List<Employee> getEmployeesWithSalaryGreaterThan(
            double salary){

        return repository.getEmployeesWithSalaryGreaterThan(
                salary);

    }
    public List<Employee> searchByDepartment(String department) {

        return repository.findByDepartment(department);

    }
    public List<Employee> searchByName(String name){

        return repository.findByNameContainingIgnoreCase(name);

    }
    public Page<Employee> getEmployeesByPage(
            int page,
            int size){

        return repository.findAll(
                PageRequest.of(page, 5));

    }
    public long getTotalEmployees(){

        return repository.count();

    }
    public double getTotalSalaryExpense(){

        return repository.findAll()
                .stream()
                .mapToDouble(Employee::getTotalSalary)
                .sum();

    }
    public double getHighestSalary(){

        return repository.findAll()
                .stream()
                .mapToDouble(Employee::getBasicSalary)
                .max()
                .orElse(0);

    }
    public double getAverageSalary(){

        return repository.findAll()
                .stream()
                .mapToDouble(Employee::getBasicSalary)
                .average()
                .orElse(0);

    }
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


    @Autowired
    private AuditLogRepository auditRepository;

    public long getPresentDays(Employee employee) {

        return attendanceRepository
                .countByEmployeeAndStatus(
                        employee,
                        "Present");
    }

    public double getPayableSalary(Employee employee) {

        long presentDays = getPresentDays(employee);

        double dailySalary =
                employee.getBasicSalary() / 30;

        return dailySalary * presentDays;
    }
}
