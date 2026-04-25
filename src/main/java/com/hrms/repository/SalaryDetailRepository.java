package com.hrms.repository;

import com.hrms.entity.SalaryDetail;
import com.hrms.entity.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalaryDetailRepository extends JpaRepository<SalaryDetail, Long> {

    List<SalaryDetail> findBySalaryRecord(SalaryRecord salaryRecord);

    List<SalaryDetail> findBySalaryRecordOrderByItemTypeDesc(SalaryRecord salaryRecord);
}
