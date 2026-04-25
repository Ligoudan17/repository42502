package com.hrms.controller;

import com.hrms.entity.Employee;
import com.hrms.entity.SalaryRecord;
import com.hrms.service.EmployeeService;
import com.hrms.service.SalaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/salaries")
public class SalaryController {

    @Autowired
    private SalaryService salaryService;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String listSalaries(Model model,
                                @RequestParam(required = false) Long employeeId,
                                @RequestParam(required = false) Integer year,
                                @RequestParam(required = false) Integer month) {
        if (year == null) {
            year = YearMonth.now().getYear();
        }
        if (month == null) {
            month = YearMonth.now().getMonthValue();
        }
        
        model.addAttribute("year", year);
        model.addAttribute("month", month);
        model.addAttribute("employees", employeeService.findByStatus("在职"));
        
        if (employeeId != null) {
            Optional<Employee> employeeOptional = employeeService.findById(employeeId);
            if (employeeOptional.isPresent()) {
                Employee employee = employeeOptional.get();
                model.addAttribute("selectedEmployee", employee);
                model.addAttribute("salaryRecords", salaryService.findByEmployee(employee));
                
                Optional<SalaryRecord> currentRecord = salaryService.findByEmployeeAndYearAndMonth(
                    employee, year, month);
                if (currentRecord.isPresent()) {
                    model.addAttribute("currentSalary", currentRecord.get());
                }
            }
        } else {
            List<SalaryRecord> salaryRecords = salaryService.findByYearAndMonth(year, month);
            model.addAttribute("salaryRecords", salaryRecords);
            
            if (salaryRecords.isEmpty()) {
                model.addAttribute("needsCalculation", true);
            }
        }
        
        return "salaries/list";
    }

    @GetMapping("/view/{id}")
    public String viewSalary(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<SalaryRecord> salaryOptional = salaryService.findByIdWithDetails(id);
        if (salaryOptional.isPresent()) {
            model.addAttribute("salary", salaryOptional.get());
            return "salaries/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "薪资记录不存在");
            return "redirect:/salaries";
        }
    }

    @PostMapping("/calculate")
    public String calculateSalary(@RequestParam Long employeeId,
                                   @RequestParam Integer year,
                                   @RequestParam Integer month,
                                   RedirectAttributes redirectAttributes) {
        try {
            Optional<Employee> employeeOptional = employeeService.findById(employeeId);
            if (employeeOptional.isPresent()) {
                SalaryRecord salaryRecord = salaryService.calculateSalary(
                    employeeOptional.get(), year, month);
                redirectAttributes.addFlashAttribute("success", "薪资计算成功");
                return "redirect:/salaries/view/" + salaryRecord.getId();
            } else {
                redirectAttributes.addFlashAttribute("error", "员工不存在");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "薪资计算失败：" + e.getMessage());
        }
        return "redirect:/salaries?employeeId=" + employeeId + "&year=" + year + "&month=" + month;
    }

    @PostMapping("/calculate-monthly")
    public String calculateMonthlySalaries(@RequestParam Integer year,
                                            @RequestParam Integer month,
                                            RedirectAttributes redirectAttributes) {
        try {
            List<SalaryRecord> records = salaryService.calculateMonthlySalaries(year, month);
            redirectAttributes.addFlashAttribute("success", 
                "成功计算" + records.size() + "名员工的薪资");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "薪资计算失败：" + e.getMessage());
        }
        return "redirect:/salaries?year=" + year + "&month=" + month;
    }

    @GetMapping("/delete/{id}")
    public String deleteSalary(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            salaryService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "薪资记录删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "删除失败：" + e.getMessage());
        }
        return "redirect:/salaries";
    }
}
