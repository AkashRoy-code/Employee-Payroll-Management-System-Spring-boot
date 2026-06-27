package com.payroll.EmployeePayrollSystem.repository;
import com.payroll.EmployeePayrollSystem.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByName(String name);
    List<Employee> findByDepartment(String department);
    List<Employee> findByNameContainingIgnoreCase(String name);
    @Query("SELECT e FROM Employee e WHERE e.basicSalary > :salary")
    List<Employee> getEmployeesWithSalaryGreaterThan(
            @Param("salary") double salary);

}