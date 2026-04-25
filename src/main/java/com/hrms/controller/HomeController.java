package com.hrms.controller;

import com.hrms.entity.Employee;
import com.hrms.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/")
    public String index(Model model) {
        List<Employee> allEmployees = employeeService.findAll();
        List<String> departments = employeeService.findAllDepartments();
        
        long totalEmployees = allEmployees.size();
        long activeEmployees = employeeService.countByStatus("在职");
        long inactiveEmployees = employeeService.countByStatus("离职");
        long totalDepartments = departments.size();
        
        model.addAttribute("totalEmployees", totalEmployees);
        model.addAttribute("activeEmployees", activeEmployees);
        model.addAttribute("inactiveEmployees", inactiveEmployees);
        model.addAttribute("totalDepartments", totalDepartments);
        
        List<Employee> recentEmployees = allEmployees.stream()
                .sorted((e1, e2) -> {
                    if (e1.getId() == null && e2.getId() == null) return 0;
                    if (e1.getId() == null) return 1;
                    if (e2.getId() == null) return -1;
                    return e2.getId().compareTo(e1.getId());
                })
                .limit(5)
                .toList();
        
        model.addAttribute("recentEmployees", recentEmployees);
        
        return "index";
    }
}
