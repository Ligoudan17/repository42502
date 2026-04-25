package com.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "salary_details")
public class SalaryDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salary_record_id", nullable = false)
    private SalaryRecord salaryRecord;

    @Column(nullable = false)
    private String itemName;

    @Column(nullable = false)
    private String itemType; // 收入、扣款

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(columnDefinition = "TEXT")
    private String description;

    public SalaryDetail() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SalaryRecord getSalaryRecord() {
        return salaryRecord;
    }

    public void setSalaryRecord(SalaryRecord salaryRecord) {
        this.salaryRecord = salaryRecord;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
