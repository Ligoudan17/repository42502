package com.hrms.service;

import com.hrms.entity.*;
import com.hrms.repository.SalaryRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class SalaryService {

    @Autowired
    private SalaryRecordRepository salaryRecordRepository;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private SalaryItemService salaryItemService;

    public List<SalaryRecord> findAll() {
        return salaryRecordRepository.findAll();
    }

    public Optional<SalaryRecord> findById(Long id) {
        return salaryRecordRepository.findById(id);
    }

    public Optional<SalaryRecord> findByIdWithDetails(Long id) {
        return salaryRecordRepository.findByIdWithDetails(id);
    }

    public List<SalaryRecord> findByEmployee(Employee employee) {
        return salaryRecordRepository.findByEmployeeOrderByYearDescMonthDesc(employee);
    }

    public List<SalaryRecord> findByYearAndMonth(int year, int month) {
        return salaryRecordRepository.findByYearAndMonth(year, month);
    }

    public Optional<SalaryRecord> findByEmployeeAndYearAndMonth(Employee employee, int year, int month) {
        return salaryRecordRepository.findByEmployeeAndYearAndMonth(employee, year, month);
    }

    public SalaryRecord save(SalaryRecord salaryRecord) {
        return salaryRecordRepository.save(salaryRecord);
    }

    public void deleteById(Long id) {
        salaryRecordRepository.deleteById(id);
    }

    public SalaryRecord calculateSalary(Employee employee, int year, int month) {
        Optional<SalaryRecord> existing = findByEmployeeAndYearAndMonth(employee, year, month);
        if (existing.isPresent()) {
            return existing.get();
        }

        SalaryRecord salaryRecord = new SalaryRecord();
        salaryRecord.setEmployee(employee);
        salaryRecord.setYear(year);
        salaryRecord.setMonth(month);
        salaryRecord.setStatus("已计算");

        Map<String, Object> attendanceSummary = attendanceService.getMonthlyAttendanceSummary(
            employee.getId(), year, month);
        
        int workDays = ((Number) attendanceSummary.get("normalDays")).intValue();
        int lateDays = ((Number) attendanceSummary.get("lateDays")).intValue();
        int absentDays = ((Number) attendanceSummary.get("absentDays")).intValue();

        BigDecimal baseSalary = new BigDecimal("5000.00");

        List<SalaryDetail> details = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalDeduction = BigDecimal.ZERO;

        SalaryDetail baseSalaryDetail = new SalaryDetail();
        baseSalaryDetail.setItemName("基本工资");
        baseSalaryDetail.setItemType("收入");
        baseSalaryDetail.setAmount(baseSalary);
        baseSalaryDetail.setDescription("员工基本工资");
        baseSalaryDetail.setSalaryRecord(salaryRecord);
        details.add(baseSalaryDetail);
        totalIncome = totalIncome.add(baseSalary);

        if (workDays > 22) {
            BigDecimal overtimeBonus = baseSalary.divide(new BigDecimal("22"), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("1.5"))
                .multiply(new BigDecimal(workDays - 22));
            if (overtimeBonus.compareTo(BigDecimal.ZERO) > 0) {
                SalaryDetail overtimeDetail = new SalaryDetail();
                overtimeDetail.setItemName("加班补贴");
                overtimeDetail.setItemType("收入");
                overtimeDetail.setAmount(overtimeBonus);
                overtimeDetail.setDescription("工作日加班补贴（" + (workDays - 22) + "天）");
                overtimeDetail.setSalaryRecord(salaryRecord);
                details.add(overtimeDetail);
                totalIncome = totalIncome.add(overtimeBonus);
            }
        }

        BigDecimal performanceBonus = baseSalary.multiply(new BigDecimal("0.1"));
        SalaryDetail performanceDetail = new SalaryDetail();
        performanceDetail.setItemName("绩效奖金");
        performanceDetail.setItemType("收入");
        performanceDetail.setAmount(performanceBonus);
        performanceDetail.setDescription("月度绩效奖金");
        performanceDetail.setSalaryRecord(salaryRecord);
        details.add(performanceDetail);
        totalIncome = totalIncome.add(performanceBonus);

        if (lateDays > 0) {
            BigDecimal lateDeduction = new BigDecimal("50.00").multiply(new BigDecimal(lateDays));
            SalaryDetail lateDetail = new SalaryDetail();
            lateDetail.setItemName("迟到扣款");
            lateDetail.setItemType("扣款");
            lateDetail.setAmount(lateDeduction);
            lateDetail.setDescription("迟到" + lateDays + "次扣款");
            lateDetail.setSalaryRecord(salaryRecord);
            details.add(lateDetail);
            totalDeduction = totalDeduction.add(lateDeduction);
        }

        if (absentDays > 0) {
            BigDecimal absentDeduction = baseSalary.divide(new BigDecimal("22"), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(absentDays))
                .multiply(new BigDecimal("2"));
            SalaryDetail absentDetail = new SalaryDetail();
            absentDetail.setItemName("缺勤扣款");
            absentDetail.setItemType("扣款");
            absentDetail.setAmount(absentDeduction);
            absentDetail.setDescription("缺勤" + absentDays + "天扣款（双倍）");
            absentDetail.setSalaryRecord(salaryRecord);
            details.add(absentDetail);
            totalDeduction = totalDeduction.add(absentDeduction);
        }

        BigDecimal socialInsurance = baseSalary.multiply(new BigDecimal("0.105"));
        SalaryDetail socialInsuranceDetail = new SalaryDetail();
        socialInsuranceDetail.setItemName("社保个人部分");
        socialInsuranceDetail.setItemType("扣款");
        socialInsuranceDetail.setAmount(socialInsurance.setScale(2, RoundingMode.HALF_UP));
        socialInsuranceDetail.setDescription("养老保险8% + 医疗保险2% + 失业保险0.5%");
        socialInsuranceDetail.setSalaryRecord(salaryRecord);
        details.add(socialInsuranceDetail);
        totalDeduction = totalDeduction.add(socialInsurance);

        BigDecimal taxableIncome = totalIncome.subtract(totalDeduction).subtract(new BigDecimal("5000"));
        if (taxableIncome.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal taxRate = BigDecimal.ZERO;
            BigDecimal quickDeduction = BigDecimal.ZERO;
            
            if (taxableIncome.compareTo(new BigDecimal("3000")) <= 0) {
                taxRate = new BigDecimal("0.03");
                quickDeduction = BigDecimal.ZERO;
            } else if (taxableIncome.compareTo(new BigDecimal("12000")) <= 0) {
                taxRate = new BigDecimal("0.10");
                quickDeduction = new BigDecimal("210");
            } else if (taxableIncome.compareTo(new BigDecimal("25000")) <= 0) {
                taxRate = new BigDecimal("0.20");
                quickDeduction = new BigDecimal("1410");
            } else if (taxableIncome.compareTo(new BigDecimal("35000")) <= 0) {
                taxRate = new BigDecimal("0.25");
                quickDeduction = new BigDecimal("2660");
            } else if (taxableIncome.compareTo(new BigDecimal("55000")) <= 0) {
                taxRate = new BigDecimal("0.30");
                quickDeduction = new BigDecimal("4410");
            } else if (taxableIncome.compareTo(new BigDecimal("80000")) <= 0) {
                taxRate = new BigDecimal("0.35");
                quickDeduction = new BigDecimal("7160");
            } else {
                taxRate = new BigDecimal("0.45");
                quickDeduction = new BigDecimal("15160");
            }
            
            BigDecimal personalTax = taxableIncome.multiply(taxRate).subtract(quickDeduction);
            if (personalTax.compareTo(BigDecimal.ZERO) > 0) {
                SalaryDetail taxDetail = new SalaryDetail();
                taxDetail.setItemName("个人所得税");
                taxDetail.setItemType("扣款");
                taxDetail.setAmount(personalTax.setScale(2, RoundingMode.HALF_UP));
                taxDetail.setDescription("应纳税所得额：" + taxableIncome.setScale(2, RoundingMode.HALF_UP) + "元");
                taxDetail.setSalaryRecord(salaryRecord);
                details.add(taxDetail);
                totalDeduction = totalDeduction.add(personalTax);
            }
        }

        salaryRecord.setBaseSalary(baseSalary);
        salaryRecord.setTotalIncome(totalIncome.setScale(2, RoundingMode.HALF_UP));
        salaryRecord.setTotalDeduction(totalDeduction.setScale(2, RoundingMode.HALF_UP));
        salaryRecord.setNetSalary(totalIncome.subtract(totalDeduction).setScale(2, RoundingMode.HALF_UP));
        salaryRecord.setDetails(details);

        return salaryRecordRepository.save(salaryRecord);
    }

    public List<SalaryRecord> calculateMonthlySalaries(int year, int month) {
        List<Employee> activeEmployees = employeeService.findByStatus("在职");
        List<SalaryRecord> results = new ArrayList<>();

        for (Employee employee : activeEmployees) {
            SalaryRecord record = calculateSalary(employee, year, month);
            results.add(record);
        }

        return results;
    }
}
