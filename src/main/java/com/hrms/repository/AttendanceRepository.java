package com.hrms.repository;

import com.hrms.entity.Attendance;
import com.hrms.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployee(Employee employee);

    List<Attendance> findByEmployeeOrderByAttendanceDateDesc(Employee employee);

    Optional<Attendance> findByEmployeeAndAttendanceDate(Employee employee, LocalDate attendanceDate);

    @Query("SELECT a FROM Attendance a WHERE a.employee.id = :employeeId AND a.attendanceDate BETWEEN :startDate AND :endDate ORDER BY a.attendanceDate")
    List<Attendance> findByEmployeeIdAndDateRange(@Param("employeeId") Long employeeId, 
                                                    @Param("startDate") LocalDate startDate, 
                                                    @Param("endDate") LocalDate endDate);

    @Query("SELECT a FROM Attendance a WHERE YEAR(a.attendanceDate) = :year AND MONTH(a.attendanceDate) = :month ORDER BY a.employee.id, a.attendanceDate")
    List<Attendance> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    @Query("SELECT a FROM Attendance a WHERE a.employee.id = :employeeId AND YEAR(a.attendanceDate) = :year AND MONTH(a.attendanceDate) = :month ORDER BY a.attendanceDate")
    List<Attendance> findByEmployeeIdAndYearAndMonth(@Param("employeeId") Long employeeId, 
                                                       @Param("year") int year, 
                                                       @Param("month") int month);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.employee.id = :employeeId AND YEAR(a.attendanceDate) = :year AND MONTH(a.attendanceDate) = :month AND a.status = :status")
    long countByEmployeeIdAndYearAndMonthAndStatus(@Param("employeeId") Long employeeId, 
                                                     @Param("year") int year, 
                                                     @Param("month") int month, 
                                                     @Param("status") String status);
}
