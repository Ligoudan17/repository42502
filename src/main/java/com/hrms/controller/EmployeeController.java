package com.hrms.controller;

import com.hrms.entity.Employee;
import com.hrms.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String listEmployees(Model model, 
                                @RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String department,
                                @RequestParam(required = false) String status) {
        List<Employee> employees;
        
        if (keyword != null && !keyword.isEmpty()) {
            employees = employeeService.searchByKeyword(keyword);
        } else if (department != null && !department.isEmpty()) {
            employees = employeeService.findByDepartment(department);
        } else if (status != null && !status.isEmpty()) {
            employees = employeeService.findByStatus(status);
        } else {
            employees = employeeService.findAll();
        }
        
        model.addAttribute("employees", employees);
        model.addAttribute("departments", employeeService.findAllDepartments());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedDepartment", department);
        model.addAttribute("selectedStatus", status);
        
        return "employees/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new Employee());
        model.addAttribute("departments", employeeService.findAllDepartments());
        return "employees/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Employee> employeeOptional = employeeService.findById(id);
        if (employeeOptional.isPresent()) {
            model.addAttribute("employee", employeeOptional.get());
            model.addAttribute("departments", employeeService.findAllDepartments());
            return "employees/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "员工不存在");
            return "redirect:/employees";
        }
    }

    @PostMapping("/save")
    public String saveEmployee(@Valid @ModelAttribute Employee employee, 
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", employeeService.findAllDepartments());
            return "employees/form";
        }
        
        try {
            employeeService.save(employee);
            redirectAttributes.addFlashAttribute("success", "员工信息保存成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "保存失败：" + e.getMessage());
        }
        
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            employeeService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "员工信息删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "删除失败：" + e.getMessage());
        }
        return "redirect:/employees";
    }

    @GetMapping("/view/{id}")
    public String viewEmployee(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Employee> employeeOptional = employeeService.findById(id);
        if (employeeOptional.isPresent()) {
            model.addAttribute("employee", employeeOptional.get());
            return "employees/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "员工不存在");
            return "redirect:/employees";
        }
    }

    @PostMapping("/update-status/{id}")
    public String updateStatus(@PathVariable Long id, 
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        Employee updatedEmployee = employeeService.updateStatus(id, status);
        if (updatedEmployee != null) {
            redirectAttributes.addFlashAttribute("success", "员工状态更新成功");
        } else {
            redirectAttributes.addFlashAttribute("error", "员工不存在");
        }
        return "redirect:/employees/view/" + id;
    }
}
