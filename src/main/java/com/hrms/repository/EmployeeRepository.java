package com.hrms.repository;

import com.hrms.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmployeeNo(String employeeNo);

    List<Employee> findByDepartment(String department);

    List<Employee> findByStatus(String status);

    @Query("SELECT e FROM Employee e WHERE e.name LIKE %:keyword% OR e.employeeNo LIKE %:keyword%")
    List<Employee> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT DISTINCT e.department FROM Employee e ORDER BY e.department")
    List<String> findAllDepartments();

    long countByStatus(String status);
}
