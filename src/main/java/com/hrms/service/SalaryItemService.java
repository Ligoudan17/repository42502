package com.hrms.service;

import com.hrms.entity.SalaryItem;
import com.hrms.repository.SalaryItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SalaryItemService {

    @Autowired
    private SalaryItemRepository salaryItemRepository;

    public List<SalaryItem> findAll() {
        return salaryItemRepository.findAll();
    }

    public Optional<SalaryItem> findById(Long id) {
        return salaryItemRepository.findById(id);
    }

    public List<SalaryItem> findByItemType(String itemType) {
        return salaryItemRepository.findByItemType(itemType);
    }

    public List<SalaryItem> findIncomeItems() {
        return salaryItemRepository.findByItemType("收入");
    }

    public List<SalaryItem> findDeductionItems() {
        return salaryItemRepository.findByItemType("扣款");
    }

    public SalaryItem save(SalaryItem salaryItem) {
        return salaryItemRepository.save(salaryItem);
    }

    public void deleteById(Long id) {
        salaryItemRepository.deleteById(id);
    }

    public BigDecimal calculateItemAmount(SalaryItem item, BigDecimal baseSalary, int workDays) {
        if (item.getIsFixed() != null && item.getIsFixed() && item.getAmount() != null) {
            return item.getAmount();
        }
        
        if (item.getFormula() != null && !item.getFormula().isEmpty()) {
            return calculateByFormula(item.getFormula(), baseSalary, workDays);
        }
        
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateByFormula(String formula, BigDecimal baseSalary, int workDays) {
        try {
            String processedFormula = formula
                .replace("基本工资", baseSalary.toString())
                .replace("出勤天数", String.valueOf(workDays))
                .replace(" ", "");
            
            return evaluateExpression(processedFormula);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    private BigDecimal evaluateExpression(String expression) {
        try {
            return new java.math.BigDecimal(expression)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (Exception e) {
            if (expression.contains("*")) {
                String[] parts = expression.split("\\*", 2);
                BigDecimal left = evaluateExpression(parts[0]);
                BigDecimal right = evaluateExpression(parts[1]);
                return left.multiply(right).setScale(2, java.math.RoundingMode.HALF_UP);
            }
            if (expression.contains("/")) {
                String[] parts = expression.split("/", 2);
                BigDecimal left = evaluateExpression(parts[0]);
                BigDecimal right = evaluateExpression(parts[1]);
                if (right.compareTo(BigDecimal.ZERO) != 0) {
                    return left.divide(right, 2, java.math.RoundingMode.HALF_UP);
                }
            }
            if (expression.contains("+")) {
                String[] parts = expression.split("\\+", 2);
                BigDecimal left = evaluateExpression(parts[0]);
                BigDecimal right = evaluateExpression(parts[1]);
                return left.add(right).setScale(2, java.math.RoundingMode.HALF_UP);
            }
            if (expression.contains("-")) {
                String[] parts = expression.split("-", 2);
                BigDecimal left = evaluateExpression(parts[0]);
                BigDecimal right = evaluateExpression(parts[1]);
                return left.subtract(right).setScale(2, java.math.RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO;
        }
    }
}
