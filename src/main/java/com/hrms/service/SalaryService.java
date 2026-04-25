package com.hrms.service;

import com.hrms.entity.*;
import com.hrms.repository.SalaryRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

    @Autowired
    private SystemConfigService systemConfigService;

    @Autowired
    private OvertimeService overtimeService;

    private static final BigDecimal DEFAULT_BASE_SALARY = new BigDecimal("5000.00");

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
        Optional<SalaryRecord> recordOptional = salaryRecordRepository.findById(id);
        if (recordOptional.isPresent()) {
            SalaryRecord record = recordOptional.get();
            record.setIsDeleted(true);
            salaryRecordRepository.save(record);
        }
    }

    public boolean isDeleted(Long id) {
        Optional<SalaryRecord> recordOptional = salaryRecordRepository.findById(id);
        return recordOptional.map(SalaryRecord::getIsDeleted).orElse(true);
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
        
        int normalDays = ((Number) attendanceSummary.get("normalDays")).intValue();
        int lateDays = ((Number) attendanceSummary.get("lateDays")).intValue();
        int absentDays = ((Number) attendanceSummary.get("absentDays")).intValue();
        
        int personalLeaveDays = ((Number) attendanceSummary.get("personalLeaveDays")).intValue();
        int sickLeaveDays = ((Number) attendanceSummary.get("sickLeaveDays")).intValue();
        int maternityLeaveDays = ((Number) attendanceSummary.get("maternityLeaveDays")).intValue();
        int annualLeaveDays = ((Number) attendanceSummary.get("annualLeaveDays")).intValue();

        BigDecimal baseSalary = employee.getBaseSalary();
        if (baseSalary == null || baseSalary.compareTo(BigDecimal.ZERO) <= 0) {
            baseSalary = DEFAULT_BASE_SALARY;
        }

        Integer workDaysPerMonth = systemConfigService.getWorkDays();
        BigDecimal taxThreshold = systemConfigService.getTaxThreshold();
        BigDecimal socialInsuranceRate = systemConfigService.getSocialInsuranceRate();
        BigDecimal lateDeductionPerTime = systemConfigService.getLateDeduction();
        BigDecimal absentDeductionMultiple = systemConfigService.getAbsentDeductionMultiple();
        BigDecimal performanceBonusRate = systemConfigService.getPerformanceBonusRate();

        List<SalaryDetail> details = new ArrayList<>();
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalDeduction = BigDecimal.ZERO;

        SalaryDetail baseSalaryDetail = new SalaryDetail();
        baseSalaryDetail.setItemName("基本工资");
        baseSalaryDetail.setItemType("收入");
        baseSalaryDetail.setAmount(baseSalary);
        baseSalaryDetail.setDescription("员工基本工资（月计薪天数：" + workDaysPerMonth + "天）");
        baseSalaryDetail.setSalaryRecord(salaryRecord);
        details.add(baseSalaryDetail);
        totalIncome = totalIncome.add(baseSalary);

        BigDecimal overtimeBonus = overtimeService.calculateMonthlyOvertimeAmount(
            employee.getId(), year, month, baseSalary);
        if (overtimeBonus.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal overtimeHours = overtimeService.getMonthlyOvertimeHours(employee.getId(), year, month);
            SalaryDetail overtimeDetail = new SalaryDetail();
            overtimeDetail.setItemName("加班补贴");
            overtimeDetail.setItemType("收入");
            overtimeDetail.setAmount(overtimeBonus);
            overtimeDetail.setDescription("加班时长：" + overtimeHours + "小时");
            overtimeDetail.setSalaryRecord(salaryRecord);
            details.add(overtimeDetail);
            totalIncome = totalIncome.add(overtimeBonus);
        }

        BigDecimal performanceBonus = baseSalary.multiply(performanceBonusRate);
        SalaryDetail performanceDetail = new SalaryDetail();
        performanceDetail.setItemName("绩效奖金");
        performanceDetail.setItemType("收入");
        performanceDetail.setAmount(performanceBonus.setScale(2, RoundingMode.HALF_UP));
        performanceDetail.setDescription("月度绩效奖金（基本工资的" + 
            performanceBonusRate.multiply(new BigDecimal("100")).intValue() + "%）");
        performanceDetail.setSalaryRecord(salaryRecord);
        details.add(performanceDetail);
        totalIncome = totalIncome.add(performanceBonus);

        if (lateDays > 0) {
            BigDecimal lateDeduction = lateDeductionPerTime.multiply(new BigDecimal(lateDays));
            SalaryDetail lateDetail = new SalaryDetail();
            lateDetail.setItemName("迟到扣款");
            lateDetail.setItemType("扣款");
            lateDetail.setAmount(lateDeduction);
            lateDetail.setDescription("迟到" + lateDays + "次扣款（每次" + lateDeductionPerTime + "元）");
            lateDetail.setSalaryRecord(salaryRecord);
            details.add(lateDetail);
            totalDeduction = totalDeduction.add(lateDeduction);
        }

        if (absentDays > 0) {
            BigDecimal dailySalary = baseSalary.divide(
                new BigDecimal(workDaysPerMonth), 4, RoundingMode.HALF_UP);
            BigDecimal absentDeduction = dailySalary
                .multiply(new BigDecimal(absentDays))
                .multiply(absentDeductionMultiple);
            
            SalaryDetail absentDetail = new SalaryDetail();
            absentDetail.setItemName("缺勤扣款");
            absentDetail.setItemType("扣款");
            absentDetail.setAmount(absentDeduction.setScale(2, RoundingMode.HALF_UP));
            
            String multipleDesc = absentDeductionMultiple.compareTo(BigDecimal.ONE) == 0 ? 
                "" : ("（" + absentDeductionMultiple + "倍日工资）");
            absentDetail.setDescription("缺勤" + absentDays + "天扣款" + multipleDesc);
            absentDetail.setSalaryRecord(salaryRecord);
            details.add(absentDetail);
            totalDeduction = totalDeduction.add(absentDeduction);
        }

        totalDeduction = totalDeduction.add(processLeaveDeduction(details, salaryRecord, baseSalary, workDaysPerMonth,
            personalLeaveDays, "事假", systemConfigService.getLeaveDeductionRate("事假")));
        totalDeduction = totalDeduction.add(processLeaveDeduction(details, salaryRecord, baseSalary, workDaysPerMonth,
            sickLeaveDays, "病假", systemConfigService.getLeaveDeductionRate("病假")));
        totalDeduction = totalDeduction.add(processLeaveDeduction(details, salaryRecord, baseSalary, workDaysPerMonth,
            maternityLeaveDays, "产假", systemConfigService.getLeaveDeductionRate("产假")));
        totalDeduction = totalDeduction.add(processLeaveDeduction(details, salaryRecord, baseSalary, workDaysPerMonth,
            annualLeaveDays, "年假", systemConfigService.getLeaveDeductionRate("年假")));

        BigDecimal socialInsurance = baseSalary.multiply(socialInsuranceRate);
        SalaryDetail socialInsuranceDetail = new SalaryDetail();
        socialInsuranceDetail.setItemName("社保个人部分");
        socialInsuranceDetail.setItemType("扣款");
        socialInsuranceDetail.setAmount(socialInsurance.setScale(2, RoundingMode.HALF_UP));
        socialInsuranceDetail.setDescription("社保费率：" + 
            socialInsuranceRate.multiply(new BigDecimal("100")).setScale(1, RoundingMode.HALF_UP) + "%");
        socialInsuranceDetail.setSalaryRecord(salaryRecord);
        details.add(socialInsuranceDetail);
        totalDeduction = totalDeduction.add(socialInsurance);

        BigDecimal taxableIncome = totalIncome.subtract(totalDeduction).subtract(taxThreshold);
        if (taxableIncome.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal personalTax = calculatePersonalIncomeTax(taxableIncome);
            if (personalTax.compareTo(BigDecimal.ZERO) > 0) {
                SalaryDetail taxDetail = new SalaryDetail();
                taxDetail.setItemName("个人所得税");
                taxDetail.setItemType("扣款");
                taxDetail.setAmount(personalTax.setScale(2, RoundingMode.HALF_UP));
                taxDetail.setDescription("应纳税所得额：" + 
                    taxableIncome.setScale(2, RoundingMode.HALF_UP) + "元，起征点：" + taxThreshold + "元");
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

    private BigDecimal processLeaveDeduction(List<SalaryDetail> details, SalaryRecord salaryRecord,
                                               BigDecimal baseSalary, int workDaysPerMonth,
                                               int leaveDays, String leaveType, BigDecimal deductionRate) {
        if (leaveDays > 0 && deductionRate.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal dailySalary = baseSalary.divide(
                new BigDecimal(workDaysPerMonth), 4, RoundingMode.HALF_UP);
            BigDecimal leaveDeduction = dailySalary
                .multiply(new BigDecimal(leaveDays))
                .multiply(deductionRate);
            
            if (leaveDeduction.compareTo(BigDecimal.ZERO) > 0) {
                SalaryDetail leaveDetail = new SalaryDetail();
                leaveDetail.setItemName(leaveType + "扣款");
                leaveDetail.setItemType("扣款");
                leaveDetail.setAmount(leaveDeduction.setScale(2, RoundingMode.HALF_UP));
                leaveDetail.setDescription(leaveType + leaveDays + "天扣款（" + 
                    deductionRate.multiply(new BigDecimal("100")).intValue() + "%日工资）");
                leaveDetail.setSalaryRecord(salaryRecord);
                details.add(leaveDetail);
                return leaveDeduction;
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculatePersonalIncomeTax(BigDecimal taxableIncome) {
        BigDecimal taxRate;
        BigDecimal quickDeduction;
        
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
        
        BigDecimal tax = taxableIncome.multiply(taxRate).subtract(quickDeduction);
        return tax.compareTo(BigDecimal.ZERO) > 0 ? tax : BigDecimal.ZERO;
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
