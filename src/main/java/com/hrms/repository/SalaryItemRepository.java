package com.hrms.repository;

import com.hrms.entity.SalaryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalaryItemRepository extends JpaRepository<SalaryItem, Long> {

    List<SalaryItem> findByItemType(String itemType);

    List<SalaryItem> findByIsFixed(Boolean isFixed);
}
