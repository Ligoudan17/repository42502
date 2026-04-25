package com.hrms.repository;

import com.hrms.entity.Employee;
import com.hrms.entity.OvertimeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface OvertimeRecordRepository extends JpaRepository<OvertimeRecord, Long> {

    List<OvertimeRecord> findByEmployee(Employee employee);

    List<OvertimeRecord> findByEmployeeOrderByOvertimeDateDesc(Employee employee);

    Optional<OvertimeRecord> findByEmployeeAndOvertimeDate(Employee employee, LocalDate overtimeDate);

    @Query("SELECT o FROM OvertimeRecord o WHERE o.employee.id = :employeeId AND o.overtimeDate BETWEEN :startDate AND :endDate ORDER BY o.overtimeDate")
    List<OvertimeRecord> findByEmployeeIdAndDateRange(@Param("employeeId") Long employeeId,
                                                        @Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT o FROM OvertimeRecord o WHERE YEAR(o.overtimeDate) = :year AND MONTH(o.overtimeDate) = :month ORDER BY o.employee.id, o.overtimeDate")
    List<OvertimeRecord> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    @Query("SELECT o FROM OvertimeRecord o WHERE o.employee.id = :employeeId AND YEAR(o.overtimeDate) = :year AND MONTH(o.overtimeDate) = :month ORDER BY o.overtimeDate")
    List<OvertimeRecord> findByEmployeeIdAndYearAndMonth(@Param("employeeId") Long employeeId,
                                                           @Param("year") int year,
                                                           @Param("month") int month);

    @Query("SELECT SUM(o.hours) FROM OvertimeRecord o WHERE o.employee.id = :employeeId AND YEAR(o.overtimeDate) = :year AND MONTH(o.overtimeDate) = :month AND o.status = '已批准'")
    Double sumApprovedHoursByEmployeeIdAndYearAndMonth(@Param("employeeId") Long employeeId,
                                                         @Param("year") int year,
                                                         @Param("month") int month);

    @Query("SELECT SUM(o.amount) FROM OvertimeRecord o WHERE o.employee.id = :employeeId AND YEAR(o.overtimeDate) = :year AND MONTH(o.overtimeDate) = :month AND o.status = '已批准'")
    java.math.BigDecimal sumApprovedAmountByEmployeeIdAndYearAndMonth(@Param("employeeId") Long employeeId,
                                                                        @Param("year") int year,
                                                                        @Param("month") int month);
}
