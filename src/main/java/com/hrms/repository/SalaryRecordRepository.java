package com.hrms.repository;

import com.hrms.entity.Employee;
import com.hrms.entity.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Long> {

    List<SalaryRecord> findByEmployee(Employee employee);

    List<SalaryRecord> findByEmployeeOrderByYearDescMonthDesc(Employee employee);

    Optional<SalaryRecord> findByEmployeeAndYearAndMonth(Employee employee, Integer year, Integer month);

    @Query("SELECT s FROM SalaryRecord s WHERE s.year = :year AND s.month = :month ORDER BY s.employee.department, s.employee.employeeNo")
    List<SalaryRecord> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    @Query("SELECT s FROM SalaryRecord s WHERE s.employee.id = :employeeId AND s.year = :year AND s.month = :month")
    Optional<SalaryRecord> findByEmployeeIdAndYearAndMonth(@Param("employeeId") Long employeeId, 
                                                              @Param("year") int year, 
                                                              @Param("month") int month);

    @Query("SELECT s FROM SalaryRecord s JOIN FETCH s.details WHERE s.id = :id")
    Optional<SalaryRecord> findByIdWithDetails(@Param("id") Long id);
}
