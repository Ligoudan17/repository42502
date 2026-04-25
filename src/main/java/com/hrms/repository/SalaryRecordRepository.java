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

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false AND s.employee = :employee")
    List<SalaryRecord> findByEmployee(@Param("employee") Employee employee);

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false AND s.employee = :employee ORDER BY s.year DESC, s.month DESC")
    List<SalaryRecord> findByEmployeeOrderByYearDescMonthDesc(@Param("employee") Employee employee);

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false AND s.employee = :employee AND s.year = :year AND s.month = :month")
    Optional<SalaryRecord> findByEmployeeAndYearAndMonth(@Param("employee") Employee employee, 
                                                           @Param("year") Integer year, 
                                                           @Param("month") Integer month);

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false AND s.year = :year AND s.month = :month ORDER BY s.employee.department, s.employee.employeeNo")
    List<SalaryRecord> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false AND s.employee.id = :employeeId AND s.year = :year AND s.month = :month")
    Optional<SalaryRecord> findByEmployeeIdAndYearAndMonth(@Param("employeeId") Long employeeId, 
                                                              @Param("year") int year, 
                                                              @Param("month") int month);

    @Query("SELECT s FROM SalaryRecord s JOIN FETCH s.details WHERE s.isDeleted = false AND s.id = :id")
    Optional<SalaryRecord> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false AND s.id = :id")
    Optional<SalaryRecord> findByIdAndNotDeleted(@Param("id") Long id);

    @Query("SELECT s FROM SalaryRecord s WHERE s.isDeleted = false")
    List<SalaryRecord> findAllNotDeleted();
}
