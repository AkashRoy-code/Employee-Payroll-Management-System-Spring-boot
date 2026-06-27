package com.payroll.EmployeePayrollSystem.mvccontroller;

import com.payroll.EmployeePayrollSystem.service.AttendanceService;
import com.payroll.EmployeePayrollSystem.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.payroll.EmployeePayrollSystem.entity.Employee;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import com.payroll.EmployeePayrollSystem.excel.ExcelExporter;
import org.apache.poi.ss.usermodel.Workbook;
import jakarta.servlet.http.HttpServletResponse;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.payroll.EmployeePayrollSystem.pdf.PDFExporter;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.payroll.EmployeePayrollSystem.repository.AuditLogRepository;
import java.time.LocalDate;
import com.payroll.EmployeePayrollSystem.entity.Attendance;
import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;



@Controller
@RequestMapping("/employees")
public class EmplloyeeViewController {

    @Autowired
    private EmployeeService service;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private EmployeeService employeeService;


    @GetMapping
    public String getEmployees(Model model){

        return "redirect:/employees/page";
    }
    @GetMapping("/addEmployee")
    public String addEmployeePage(){

        return "addemployee";

    }
    @PostMapping("/saveEmployee")
    public String saveEmployee(Employee employee){

        service.addEmployee(employee);

        return "redirect:/employees";

    }
    @GetMapping("/deleteEmployee/{id}")
    public String deleteEmployee(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes){

        service.deleteEmployee(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Employee Deleted Successfully");

        return "redirect:/employees";

    }
    @GetMapping("/updateEmployee/{id}")
    public String showUpdatePage(@PathVariable Long id,
                                 Model model){

        Employee employee =
                service.getEmployeeById(id);

        model.addAttribute(
                "employee",
                employee);

        return "updateemployee";
    }
    @PostMapping("/updateEmployee")
    public String updateEmployee(Employee employee){

        service.updateEmployee(
                employee.getId(),
                employee);

        return "redirect:/employees";

    }
    @GetMapping("/searchName")
    public String searchName(
            @RequestParam String name,
            Model model){

        List<Employee> employees = service.searchByName(name);

        model.addAttribute("employees", employees);

        model.addAttribute("employeeCount", service.getAllEmployees().size());

        model.addAttribute("salaryExpense",
                service.getAllEmployees()
                        .stream()
                        .mapToDouble(Employee::getTotalSalary)
                        .sum());

        model.addAttribute("highestSalary",
                service.getAllEmployees()
                        .stream()
                        .mapToDouble(Employee::getTotalSalary)
                        .max()
                        .orElse(0));

        model.addAttribute("averageSalary",
                service.getAllEmployees()
                        .stream()
                        .mapToDouble(Employee::getTotalSalary)
                        .average()
                        .orElse(0));

        model.addAttribute("salaryData", service.getAllEmployees());

        Map<String,Integer> departmentMap = new HashMap<>();

        for(Employee e : service.getAllEmployees()){
            departmentMap.put(
                    e.getDepartment(),
                    departmentMap.getOrDefault(
                            e.getDepartment(),0)+1);
        }

        model.addAttribute("departmentMap", departmentMap);

        model.addAttribute("currentPage",1);
        model.addAttribute("totalPages",1);

        Map<Long, Long> presentDaysMap = new HashMap<>();
        Map<Long, Double> payableSalaryMap = new HashMap<>();

        for(Employee employee : employees){

            presentDaysMap.put(
                    employee.getId(),
                    service.getPresentDays(employee));

            payableSalaryMap.put(
                    employee.getId(),
                    service.getPayableSalary(employee));
        }

        model.addAttribute(
                "presentDaysMap",
                presentDaysMap);

        model.addAttribute(
                "payableSalaryMap",
                payableSalaryMap);

        return "employeelist";
    }



    @GetMapping("/searchDepartment")
    public String searchDepartment(
            @RequestParam String department,
            Model model){

        List<Employee> employees =
                service.searchByDepartment(department);

        model.addAttribute("employees", employees);

        // Dashboard Statistics
        model.addAttribute(
                "employeeCount",
                service.getAllEmployees().size());

        model.addAttribute(
                "salaryExpense",
                service.getAllEmployees()
                        .stream()
                        .mapToDouble(Employee::getTotalSalary)
                        .sum());

        model.addAttribute(
                "highestSalary",
                service.getAllEmployees()
                        .stream()
                        .mapToDouble(Employee::getTotalSalary)
                        .max()
                        .orElse(0));

        model.addAttribute(
                "averageSalary",
                service.getAllEmployees()
                        .stream()
                        .mapToDouble(Employee::getTotalSalary)
                        .average()
                        .orElse(0));

        // Chart Data
        model.addAttribute(
                "salaryData",
                service.getAllEmployees());

        Map<String,Integer> departmentMap =
                new HashMap<>();

        for(Employee e : service.getAllEmployees()){

            departmentMap.put(
                    e.getDepartment(),
                    departmentMap.getOrDefault(
                            e.getDepartment(),0)+1
            );
        }

        model.addAttribute(
                "departmentMap",
                departmentMap);

        // Pagination values to avoid Thymeleaf errors
        model.addAttribute("currentPage",1);
        model.addAttribute("totalPages",1);

        Map<Long, Long> presentDaysMap = new HashMap<>();
        Map<Long, Double> payableSalaryMap = new HashMap<>();

        for(Employee employee : employees){

            presentDaysMap.put(
                    employee.getId(),
                    service.getPresentDays(employee));

            payableSalaryMap.put(
                    employee.getId(),
                    service.getPayableSalary(employee));
        }

        model.addAttribute(
                "presentDaysMap",
                presentDaysMap);

        model.addAttribute(
                "payableSalaryMap",
                payableSalaryMap);

        return "employeelist";
    }


    @GetMapping("/page")


    public String getEmployeesByPage(
            @RequestParam(defaultValue = "0")
            int page,
            Model model){

        Page<Employee> employeePage =
                service.getEmployeesByPage(page, 5);

        model.addAttribute(
                "employees",
                employeePage.getContent());

        model.addAttribute(
                "salaryData",
                employeePage.getContent()
        );

        model.addAttribute(
                "departmentData",
                employeePage.getContent()
        );

        model.addAttribute(
                "currentPage",
                page+1);

        model.addAttribute(
                "totalPages",
                employeePage.getTotalPages());
        model.addAttribute(
                "employeeCount",
                service.getTotalEmployees());

        model.addAttribute(
                "salaryExpense",
                service.getTotalSalaryExpense());

        model.addAttribute(
                "highestSalary",
                service.getHighestSalary());

        model.addAttribute(
                "averageSalary",
                service.getAverageSalary());
        Map<String,Integer> deptMap =
                new HashMap<>();

        for(Employee e : service.getAllEmployees()){

            deptMap.put(
                    e.getDepartment(),

                    deptMap.getOrDefault(
                            e.getDepartment(),0)+1
            );
        }

        model.addAttribute(
                "departmentMap",
                deptMap
        );

        Map<Long, Long> presentDaysMap = new HashMap<>();
        Map<Long, Double> payableSalaryMap = new HashMap<>();

        for(Employee employee : employeePage.getContent()){

            presentDaysMap.put(
                    employee.getId(),
                    service.getPresentDays(employee));

            payableSalaryMap.put(
                    employee.getId(),
                    service.getPayableSalary(employee));
        }

        model.addAttribute(
                "presentDaysMap",
                presentDaysMap);

        model.addAttribute(
                "payableSalaryMap",
                payableSalaryMap);


        return "employeelist";
    }
    @GetMapping("/export/excel")
    public void exportExcel(
            HttpServletResponse response)
            throws Exception {

        response.setContentType(
                "application/octet-stream");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=employees.xlsx");

        List<Employee> employees =
                service.getAllEmployees();

        ExcelExporter exporter =
                new ExcelExporter();

        Workbook workbook =
                exporter.export(employees);

        workbook.write(
                response.getOutputStream());

        workbook.close();
    }
    @GetMapping("/export/pdf")
    public void exportPDF(HttpServletResponse response)
            throws Exception {

        response.setContentType("application/pdf");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=employees.pdf");

        Document document =
                new Document(PageSize.A4);

        PdfWriter.getInstance(
                document,
                response.getOutputStream());

        document.open();

        Font font = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD);

        font.setSize(18);

        Paragraph p =
                new Paragraph(
                        "Employee Payroll Report",
                        font);

        p.setAlignment(Paragraph.ALIGN_CENTER);

        document.add(p);

        document.add(new Paragraph(" "));

        PdfPTable table =
                new PdfPTable(6);

        table.setWidthPercentage(100);

        table.addCell("ID");
        table.addCell("Name");
        table.addCell("Department");
        table.addCell("Basic Salary");
        table.addCell("Attendance Days");
        table.addCell("Total Salary");

        PDFExporter exporter =
                new PDFExporter();

        exporter.export(
                service.getAllEmployees(),
                table);

        document.add(table);

        document.close();
    }

    @Autowired
    private AuditLogRepository auditRepository;

    @GetMapping("/audit")
    public String auditLogs(Model model){

        model.addAttribute(
                "logs",
                auditRepository.findAll());

        return "auditlogs";
    }

    @GetMapping("/attendance")
    public String attendancePage(Model model){

        model.addAttribute(
                "employees",
                service.getAllEmployees());

        return "attendance";
    }


    @PostMapping("/attendance/save")
    public String saveAttendance(
            @RequestParam Long employeeId,
            @RequestParam String attendanceDate,
            @RequestParam String status){

        Employee employee =
                employeeService.getEmployeeById(employeeId);

        Attendance attendance = new Attendance();

        attendance.setEmployee(employee);

        attendance.setAttendanceDate(
                LocalDate.parse(attendanceDate));

        attendance.setStatus(status);

        attendanceService.saveAttendance(
                attendance);

        return "redirect:/employees/attendance";
    }
    @GetMapping("/attendance/history")
    public String attendanceHistory(Model model){

        model.addAttribute(
                "attendances",
                attendanceService.getAllAttendance());
        model.addAttribute(
                "employees",
                service.getAllEmployees());

        return "attendance-history";
    }

    @GetMapping("/employees")
    public String employeeList(Model model){

        List<Employee> employees =
                service.getAllEmployees();

        Map<Long, Long> presentDaysMap = new HashMap<>();
        Map<Long, Double> payableSalaryMap = new HashMap<>();

        for(Employee employee : employees){

            presentDaysMap.put(
                    employee.getId(),
                    service.getPresentDays(employee));

            payableSalaryMap.put(
                    employee.getId(),
                    service.getPayableSalary(employee));
        }

        model.addAttribute("employees", employees);
        model.addAttribute("presentDaysMap", presentDaysMap);
        model.addAttribute("payableSalaryMap", payableSalaryMap);

        return "employeelist";
    }

    @GetMapping("/payslip/{id}")
    public void generatePayslip(
            @PathVariable Long id,
            HttpServletResponse response)
            throws Exception {

        Employee employee =
                service.getEmployeeById(id);

        long presentDays =
                service.getPresentDays(employee);

        double payableSalary =
                service.getPayableSalary(employee);

        response.setContentType(
                "application/pdf");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=payslip.pdf");

        Document document =
                new Document(PageSize.A4);

        PdfWriter.getInstance(
                document,
                response.getOutputStream());

        document.open();

        Font titleFont =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        20);

        Paragraph title =
                new Paragraph(
                        "EMPLOYEE PAYSLIP",
                        titleFont);

        title.setAlignment(
                Paragraph.ALIGN_CENTER);

        document.add(title);

        document.add(new Paragraph(" "));

        document.add(
                new Paragraph(
                        "Employee Name : "
                                + employee.getName()));

        document.add(
                new Paragraph(
                        "Department : "
                                + employee.getDepartment()));

        document.add(
                new Paragraph(
                        "Present Days : "
                                + presentDays));

        document.add(
                new Paragraph(
                        "Basic Salary : ₹"
                                + employee.getBasicSalary()));

        document.add(
                new Paragraph(
                        "Payable Salary : ₹"
                                + payableSalary));

        document.add(
                new Paragraph(
                        "Generated On : "
                                + LocalDate.now()));

        document.add(new Paragraph(" "));
        document.add(
                new Paragraph(
                        "Thank you"));

        document.close();
    }

}