package com.hrms.service;

import com.hrms.entity.Attendance;
import com.hrms.entity.Employee;
import com.hrms.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
@Transactional
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmployeeService employeeService;

    public List<Attendance> findAll() {
        return attendanceRepository.findAll();
    }

    public Optional<Attendance> findById(Long id) {
        return attendanceRepository.findById(id);
    }

    public Attendance save(Attendance attendance) {
        if (attendance.getStatus() == null || attendance.getStatus().isEmpty()) {
            attendance.setStatus("正常");
        }
        return attendanceRepository.save(attendance);
    }

    public void deleteById(Long id) {
        attendanceRepository.deleteById(id);
    }

    public List<Attendance> findByEmployee(Employee employee) {
        return attendanceRepository.findByEmployeeOrderByAttendanceDateDesc(employee);
    }

    public Optional<Attendance> findByEmployeeAndDate(Employee employee, LocalDate date) {
        return attendanceRepository.findByEmployeeAndAttendanceDate(employee, date);
    }

    public List<Attendance> findByEmployeeIdAndDateRange(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByEmployeeIdAndDateRange(employeeId, startDate, endDate);
    }

    public List<Attendance> findByYearAndMonth(int year, int month) {
        return attendanceRepository.findByYearAndMonth(year, month);
    }

    public List<Attendance> findByEmployeeIdAndYearAndMonth(Long employeeId, int year, int month) {
        return attendanceRepository.findByEmployeeIdAndYearAndMonth(employeeId, year, month);
    }

    public Map<String, Object> getMonthlyAttendanceSummary(Long employeeId, int year, int month) {
        Map<String, Object> summary = new HashMap<>();
        
        List<Attendance> attendances = findByEmployeeIdAndYearAndMonth(employeeId, year, month);
        
        long normalDays = 0;
        long lateDays = 0;
        long earlyLeaveDays = 0;
        long absentDays = 0;
        long leaveDays = 0;
        
        long personalLeaveDays = 0;
        long sickLeaveDays = 0;
        long maternityLeaveDays = 0;
        long annualLeaveDays = 0;
        long otherLeaveDays = 0;
        
        for (Attendance attendance : attendances) {
            String status = attendance.getStatus();
            if ("正常".equals(status)) {
                normalDays++;
            } else if ("迟到".equals(status)) {
                lateDays++;
            } else if ("早退".equals(status)) {
                earlyLeaveDays++;
            } else if ("缺勤".equals(status)) {
                absentDays++;
            } else if ("请假".equals(status)) {
                leaveDays++;
                String leaveType = attendance.getLeaveType();
                if ("事假".equals(leaveType)) {
                    personalLeaveDays++;
                } else if ("病假".equals(leaveType)) {
                    sickLeaveDays++;
                } else if ("产假".equals(leaveType)) {
                    maternityLeaveDays++;
                } else if ("年假".equals(leaveType)) {
                    annualLeaveDays++;
                } else {
                    otherLeaveDays++;
                }
            }
        }
        
        YearMonth yearMonth = YearMonth.of(year, month);
        int totalDaysInMonth = yearMonth.lengthOfMonth();
        
        summary.put("year", year);
        summary.put("month", month);
        summary.put("totalDaysInMonth", totalDaysInMonth);
        summary.put("attendanceDays", attendances.size());
        summary.put("normalDays", normalDays);
        summary.put("lateDays", lateDays);
        summary.put("earlyLeaveDays", earlyLeaveDays);
        summary.put("absentDays", absentDays);
        summary.put("leaveDays", leaveDays);
        
        summary.put("personalLeaveDays", personalLeaveDays);
        summary.put("sickLeaveDays", sickLeaveDays);
        summary.put("maternityLeaveDays", maternityLeaveDays);
        summary.put("annualLeaveDays", annualLeaveDays);
        summary.put("otherLeaveDays", otherLeaveDays);
        
        summary.put("attendances", attendances);
        
        return summary;
    }

    public List<Map<String, Object>> getAllEmployeesMonthlySummary(int year, int month) {
        List<Map<String, Object>> summaries = new ArrayList<>();
        
        List<Employee> employees = employeeService.findByStatus("在职");
        
        for (Employee employee : employees) {
            Map<String, Object> summary = getMonthlyAttendanceSummary(employee.getId(), year, month);
            summary.put("employee", employee);
            summaries.add(summary);
        }
        
        return summaries;
    }

    public void generateMonthlyAttendance(int year, int month) {
        List<Employee> activeEmployees = employeeService.findByStatus("在职");
        
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate firstDay = yearMonth.atDay(1);
        LocalDate lastDay = yearMonth.atEndOfMonth();
        
        for (Employee employee : activeEmployees) {
            LocalDate currentDate = firstDay;
            while (!currentDate.isAfter(lastDay)) {
                Optional<Attendance> existing = findByEmployeeAndDate(employee, currentDate);
                if (existing.isEmpty()) {
                    Attendance attendance = new Attendance();
                    attendance.setEmployee(employee);
                    attendance.setAttendanceDate(currentDate);
                    attendance.setStatus("正常");
                    save(attendance);
                }
                currentDate = currentDate.plusDays(1);
            }
        }
    }
}
