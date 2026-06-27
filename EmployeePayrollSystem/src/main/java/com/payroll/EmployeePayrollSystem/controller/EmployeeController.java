package com.payroll.EmployeePayrollSystem.controller;
import org.springframework.http.ResponseEntity;
import com.payroll.EmployeePayrollSystem.entity.Employee;
import com.payroll.EmployeePayrollSystem.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.payroll.EmployeePayrollSystem.dto.EmployeeDTO;
import org.springframework.data.domain.Page;
import org.springframework.ui.Model;
import com.payroll.EmployeePayrollSystem.repository.AuditLogRepository;



import java.util.List;

@RestController
@RequestMapping("/employee")

public class EmployeeController {
    @Autowired
    private EmployeeService service;


    @Autowired
    private AuditLogRepository auditRepository;

    @PostMapping("/add")
    public ResponseEntity<Employee> addEmployee(
            @Valid @RequestBody EmployeeDTO employeeDTO){

        Employee employee = new Employee();

        employee.setName(employeeDTO.getName());
        employee.setDepartment(employeeDTO.getDepartment());
        employee.setBasicSalary(employeeDTO.getBasicSalary());
        employee.setAttendanceDays(employeeDTO.getAttendanceDays());

        Employee savedEmployee = service.addEmployee(employee);

        return ResponseEntity.ok(savedEmployee);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Employee>> getAllEmployees(){

        return ResponseEntity.ok(
                service.getAllEmployees()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(
            @PathVariable Long id){

        Employee employee = service.getEmployeeById(id);

        return ResponseEntity.ok(employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(
            @PathVariable Long id){

        service.deleteEmployee(id);

        return ResponseEntity.ok(
                "Employee deleted successfully"
        );
    }

    @PutMapping("/update/{id}")
    public Employee updateEmployee(@PathVariable Long id,
                                   @RequestBody Employee employee) {

        return service.updateEmployee(id, employee);
    }

    @GetMapping("/search/{name}")
    public List<Employee> searchEmployee(@PathVariable String name) {

        return service.searchEmployee(name);
    }
    @GetMapping("/department/{department}")
    public ResponseEntity<List<Employee>> getEmployeeByDepartment(
            @PathVariable String department){

        List<Employee> employees =
                service.getEmployeeByDepartment(department);

        return ResponseEntity.ok(employees);

    }
    @GetMapping("/salary/{salary}")
    public ResponseEntity<List<Employee>>
    getEmployeesWithSalaryGreaterThan(
            @PathVariable double salary){

        return ResponseEntity.ok(
                service.getEmployeesWithSalaryGreaterThan(
                        salary));

    }
    @GetMapping("/page")
    public ResponseEntity<Page<Employee>>
    getEmployeesByPage(
            @RequestParam int page,
            @RequestParam int size){

        return ResponseEntity.ok(
                service.getEmployeesByPage(page, 5));

    }


}
