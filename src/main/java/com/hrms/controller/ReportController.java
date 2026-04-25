package com.hrms.controller;

import com.hrms.service.EmployeeService;
import com.hrms.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private EmployeeService employeeService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("employees", employeeService.findByStatus("在职"));
        model.addAttribute("currentYear", YearMonth.now().getYear());
        model.addAttribute("currentMonth", YearMonth.now().getMonthValue());
        return "reports/index";
    }

    @GetMapping("/employee-roster")
    public ResponseEntity<byte[]> downloadEmployeeRoster() {
        try {
            byte[] data = reportService.generateEmployeeRoster();
            
            String filename = "员工花名册_" + 
                YearMonth.now().format(DateTimeFormatter.ofPattern("yyyyMM")) + ".xlsx";
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/attendance-summary")
    public ResponseEntity<byte[]> downloadAttendanceSummary(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        try {
            byte[] data = reportService.generateAttendanceSummary(year, month);
            
            String filename = year + "年" + month + "月考勤汇总表.xlsx";
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/salary-sheet")
    public ResponseEntity<byte[]> downloadSalarySheet(
            @RequestParam Integer year,
            @RequestParam Integer month) {
        try {
            byte[] data = reportService.generateSalarySheet(year, month);
            
            String filename = year + "年" + month + "月薪资单.xlsx";
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/employee-salary-detail")
    public ResponseEntity<byte[]> downloadEmployeeSalaryDetail(
            @RequestParam Long employeeId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        try {
            byte[] data = reportService.generateEmployeeSalaryDetail(employeeId, year, month);
            
            if (data.length == 0) {
                return ResponseEntity.notFound().build();
            }
            
            String filename = "员工薪资明细_" + year + "年" + month + "月.xlsx";
            
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=" + URLEncoder.encode(filename, StandardCharsets.UTF_8))
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
