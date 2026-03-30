package com.example.hrms.repository;

import com.example.hrms.model.Salary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SalaryRepository extends JpaRepository<Salary, Long> {

    List<Salary> findByEmployeeId(Long employeeId);

    @Query("SELECT COALESCE(SUM(s.amount), 0) FROM Salary s WHERE s.month = :month AND s.year = :year")
    Double sumByMonthAndYear(@Param("month") String month, @Param("year") int year);

    List<Salary> findByYear(int year);

    List<Salary> findByMonthAndYear(String month, int year);

    @Query("SELECT COALESCE(SUM(s.amount), 0) FROM Salary s WHERE s.employeeId = :employeeId")
    Double getTotalSalaryByEmployee(@Param("employeeId") Long employeeId);

    @Query("SELECT s.month, SUM(s.amount) FROM Salary s WHERE s.year = :year GROUP BY s.month")
    List<Object[]> getMonthlySalarySummary(@Param("year") int year);
}