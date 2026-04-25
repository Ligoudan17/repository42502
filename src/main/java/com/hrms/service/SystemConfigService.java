package com.hrms.service;

import com.hrms.entity.SystemConfig;
import com.hrms.repository.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SystemConfigService {

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    @PostConstruct
    public void initDefaultConfigs() {
        initConfigIfNotExists("tax.threshold", "5000", "TAX", "个人所得税起征点（元）");
        initConfigIfNotExists("social.insurance.rate", "0.105", "SOCIAL_INSURANCE", "社保个人部分总费率（养老保险8% + 医疗保险2% + 失业保险0.5%）");
        initConfigIfNotExists("social.insurance.pension.rate", "0.08", "SOCIAL_INSURANCE", "养老保险个人费率");
        initConfigIfNotExists("social.insurance.medical.rate", "0.02", "SOCIAL_INSURANCE", "医疗保险个人费率");
        initConfigIfNotExists("social.insurance.unemployment.rate", "0.005", "SOCIAL_INSURANCE", "失业保险个人费率");
        initConfigIfNotExists("salary.work.days", "22", "SALARY", "月计薪天数");
        initConfigIfNotExists("salary.late.deduction", "50", "SALARY", "每次迟到扣款金额（元）");
        initConfigIfNotExists("salary.absent.deduction.multiple", "1", "SALARY", "缺勤扣款倍数（1为正常日工资，2为双倍，建议根据公司制度设置）");
        initConfigIfNotExists("salary.performance.bonus.rate", "0.1", "SALARY", "绩效奖金比例（基本工资的百分比）");
        initConfigIfNotExists("salary.overtime.rate", "1.5", "SALARY", "加班工资倍数（1.5为工作日加班，2为周末，3为节假日）");
        initConfigIfNotExists("leave.personal.deduction.rate", "1.0", "LEAVE", "事假扣款比例（1.0为全额日工资）");
        initConfigIfNotExists("leave.sick.deduction.rate", "0.5", "LEAVE", "病假扣款比例（0.5为日工资的50%）");
        initConfigIfNotExists("leave.maternity.deduction.rate", "0.0", "LEAVE", "产假扣款比例（0.0为全额带薪）");
        initConfigIfNotExists("leave.annual.deduction.rate", "0.0", "LEAVE", "年假扣款比例（0.0为全额带薪）");
    }

    private void initConfigIfNotExists(String key, String value, String type, String description) {
        if (!systemConfigRepository.existsByConfigKey(key)) {
            SystemConfig config = new SystemConfig(key, value, type, description);
            systemConfigRepository.save(config);
        }
    }

    public List<SystemConfig> findAll() {
        return systemConfigRepository.findAll();
    }

    public Optional<SystemConfig> findById(Long id) {
        return systemConfigRepository.findById(id);
    }

    public Optional<SystemConfig> findByConfigKey(String configKey) {
        return systemConfigRepository.findByConfigKey(configKey);
    }

    public List<SystemConfig> findByConfigType(String configType) {
        return systemConfigRepository.findByConfigType(configType);
    }

    public SystemConfig save(SystemConfig config) {
        return systemConfigRepository.save(config);
    }

    public void deleteById(Long id) {
        systemConfigRepository.deleteById(id);
    }

    public String getStringValue(String key, String defaultValue) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfig::getConfigValue)
                .orElse(defaultValue);
    }

    public Integer getIntValue(String key, Integer defaultValue) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfig::getIntValue)
                .orElse(defaultValue);
    }

    public BigDecimal getBigDecimalValue(String key, BigDecimal defaultValue) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfig::getBigDecimalValue)
                .orElse(defaultValue);
    }

    public Double getDoubleValue(String key, Double defaultValue) {
        return systemConfigRepository.findByConfigKey(key)
                .map(SystemConfig::getDoubleValue)
                .orElse(defaultValue);
    }

    public BigDecimal getTaxThreshold() {
        return getBigDecimalValue("tax.threshold", new BigDecimal("5000"));
    }

    public BigDecimal getSocialInsuranceRate() {
        return getBigDecimalValue("social.insurance.rate", new BigDecimal("0.105"));
    }

    public Integer getWorkDays() {
        return getIntValue("salary.work.days", 22);
    }

    public BigDecimal getLateDeduction() {
        return getBigDecimalValue("salary.late.deduction", new BigDecimal("50"));
    }

    public BigDecimal getAbsentDeductionMultiple() {
        return getBigDecimalValue("salary.absent.deduction.multiple", new BigDecimal("1"));
    }

    public BigDecimal getPerformanceBonusRate() {
        return getBigDecimalValue("salary.performance.bonus.rate", new BigDecimal("0.1"));
    }

    public BigDecimal getOvertimeRate() {
        return getBigDecimalValue("salary.overtime.rate", new BigDecimal("1.5"));
    }

    public BigDecimal getLeaveDeductionRate(String leaveType) {
        switch (leaveType) {
            case "事假":
                return getBigDecimalValue("leave.personal.deduction.rate", new BigDecimal("1.0"));
            case "病假":
                return getBigDecimalValue("leave.sick.deduction.rate", new BigDecimal("0.5"));
            case "产假":
                return getBigDecimalValue("leave.maternity.deduction.rate", new BigDecimal("0.0"));
            case "年假":
                return getBigDecimalValue("leave.annual.deduction.rate", new BigDecimal("0.0"));
            default:
                return getBigDecimalValue("leave.personal.deduction.rate", new BigDecimal("1.0"));
        }
    }
}
