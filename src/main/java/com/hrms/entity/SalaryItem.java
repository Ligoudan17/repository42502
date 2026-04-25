package com.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "salary_items")
public class SalaryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String itemName; // 例如：基本工资、岗位津贴、绩效奖金、社保扣款、个税等

    @Column(nullable = false)
    private String itemType; // 收入、扣款

    private BigDecimal amount; // 固定金额，如果是固定项

    private String formula; // 计算公式，例如：基本工资 * 0.1

    private Boolean isFixed; // 是否固定金额

    @Column(columnDefinition = "TEXT")
    private String description;

    public SalaryItem() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getFormula() {
        return formula;
    }

    public void setFormula(String formula) {
        this.formula = formula;
    }

    public Boolean getIsFixed() {
        return isFixed;
    }

    public void setIsFixed(Boolean isFixed) {
        this.isFixed = isFixed;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
