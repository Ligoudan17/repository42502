package com.hrms.service;

import com.hrms.entity.Employee;
import com.hrms.entity.OvertimeRecord;
import com.hrms.repository.OvertimeRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OvertimeService {

    @Autowired
    private OvertimeRecordRepository overtimeRecordRepository;

    @Autowired
    private SystemConfigService systemConfigService;

    public List<OvertimeRecord> findAll() {
        return overtimeRecordRepository.findAll();
    }

    public Optional<OvertimeRecord> findById(Long id) {
        return overtimeRecordRepository.findById(id);
    }

    public List<OvertimeRecord> findByEmployee(Employee employee) {
        return overtimeRecordRepository.findByEmployeeOrderByOvertimeDateDesc(employee);
    }

    public List<OvertimeRecord> findByEmployeeIdAndYearAndMonth(Long employeeId, int year, int month) {
        return overtimeRecordRepository.findByEmployeeIdAndYearAndMonth(employeeId, year, month);
    }

    public OvertimeRecord save(OvertimeRecord overtimeRecord) {
        if (overtimeRecord.getStatus() == null || overtimeRecord.getStatus().isEmpty()) {
            overtimeRecord.setStatus("待审批");
        }
        return overtimeRecordRepository.save(overtimeRecord);
    }

    public void deleteById(Long id) {
        overtimeRecordRepository.deleteById(id);
    }

    public BigDecimal calculateMonthlyOvertimeAmount(Long employeeId, int year, int month, BigDecimal baseSalary) {
        BigDecimal approvedAmount = overtimeRecordRepository.sumApprovedAmountByEmployeeIdAndYearAndMonth(
            employeeId, year, month);
        
        if (approvedAmount != null) {
            return approvedAmount;
        }
        
        Double approvedHours = overtimeRecordRepository.sumApprovedHoursByEmployeeIdAndYearAndMonth(
            employeeId, year, month);
        
        if (approvedHours != null && approvedHours > 0 && baseSalary != null) {
            Integer workDays = systemConfigService.getWorkDays();
            BigDecimal dailySalary = baseSalary.divide(new BigDecimal(workDays), 4, RoundingMode.HALF_UP);
            BigDecimal hourlySalary = dailySalary.divide(new BigDecimal("8"), 4, RoundingMode.HALF_UP);
            BigDecimal overtimeRate = systemConfigService.getOvertimeRate();
            
            return hourlySalary
                .multiply(new BigDecimal(approvedHours))
                .multiply(overtimeRate)
                .setScale(2, RoundingMode.HALF_UP);
        }
        
        return BigDecimal.ZERO;
    }

    public BigDecimal getMonthlyOvertimeHours(Long employeeId, int year, int month) {
        Double hours = overtimeRecordRepository.sumApprovedHoursByEmployeeIdAndYearAndMonth(
            employeeId, year, month);
        if (hours == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(hours).setScale(2, RoundingMode.HALF_UP);
    }
}
