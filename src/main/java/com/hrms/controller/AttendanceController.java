package com.hrms.controller;

import com.hrms.entity.Attendance;
import com.hrms.entity.Employee;
import com.hrms.service.AttendanceService;
import com.hrms.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/attendances")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String listAttendances(Model model,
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
                model.addAttribute("attendanceSummary", 
                    attendanceService.getMonthlyAttendanceSummary(employeeId, year, month));
            }
        } else {
            model.addAttribute("monthlySummaries", 
                attendanceService.getAllEmployeesMonthlySummary(year, month));
        }
        
        return "attendances/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model,
                               @RequestParam(required = false) Long employeeId,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Attendance attendance = new Attendance();
        if (employeeId != null) {
            Optional<Employee> employeeOptional = employeeService.findById(employeeId);
            employeeOptional.ifPresent(attendance::setEmployee);
        }
        if (date != null) {
            attendance.setAttendanceDate(date);
        }
        
        model.addAttribute("attendance", attendance);
        model.addAttribute("employees", employeeService.findByStatus("在职"));
        model.addAttribute("statuses", List.of("正常", "迟到", "早退", "缺勤", "请假"));
        
        return "attendances/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Attendance> attendanceOptional = attendanceService.findById(id);
        if (attendanceOptional.isPresent()) {
            model.addAttribute("attendance", attendanceOptional.get());
            model.addAttribute("employees", employeeService.findByStatus("在职"));
            model.addAttribute("statuses", List.of("正常", "迟到", "早退", "缺勤", "请假"));
            return "attendances/form";
        } else {
            redirectAttributes.addFlashAttribute("error", "考勤记录不存在");
            return "redirect:/attendances";
        }
    }

    @PostMapping("/save")
    public String saveAttendance(@Valid @ModelAttribute Attendance attendance,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employees", employeeService.findByStatus("在职"));
            model.addAttribute("statuses", List.of("正常", "迟到", "早退", "缺勤", "请假"));
            return "attendances/form";
        }
        
        try {
            Optional<Attendance> existing = attendanceService.findByEmployeeAndDate(
                attendance.getEmployee(), attendance.getAttendanceDate());
            
            if (existing.isPresent() && !existing.get().getId().equals(attendance.getId())) {
                model.addAttribute("error", "该员工该日期已有考勤记录");
                model.addAttribute("employees", employeeService.findByStatus("在职"));
                model.addAttribute("statuses", List.of("正常", "迟到", "早退", "缺勤", "请假"));
                return "attendances/form";
            }
            
            attendanceService.save(attendance);
            redirectAttributes.addFlashAttribute("success", "考勤记录保存成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "保存失败：" + e.getMessage());
        }
        
        return "redirect:/attendances";
    }

    @GetMapping("/delete/{id}")
    public String deleteAttendance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            attendanceService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "考勤记录删除成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "删除失败：" + e.getMessage());
        }
        return "redirect:/attendances";
    }

    @GetMapping("/view/{id}")
    public String viewAttendance(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Attendance> attendanceOptional = attendanceService.findById(id);
        if (attendanceOptional.isPresent()) {
            model.addAttribute("attendance", attendanceOptional.get());
            return "attendances/view";
        } else {
            redirectAttributes.addFlashAttribute("error", "考勤记录不存在");
            return "redirect:/attendances";
        }
    }

    @PostMapping("/generate-monthly")
    public String generateMonthlyAttendance(@RequestParam Integer year,
                                             @RequestParam Integer month,
                                             RedirectAttributes redirectAttributes) {
        try {
            attendanceService.generateMonthlyAttendance(year, month);
            redirectAttributes.addFlashAttribute("success", "月度考勤记录生成成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "生成失败：" + e.getMessage());
        }
        return "redirect:/attendances?year=" + year + "&month=" + month;
    }

    @GetMapping("/summary")
    @ResponseBody
    public Map<String, Object> getSummary(@RequestParam Long employeeId,
                                           @RequestParam Integer year,
                                           @RequestParam Integer month) {
        return attendanceService.getMonthlyAttendanceSummary(employeeId, year, month);
    }
}
