package com.example.hrms.repository;

import com.example.hrms.model.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    List<Leave> findByEmployeeId(Long employeeId);

    long countByStatus(String status);

    List<Leave> findByEmployeeIdAndStatus(Long employeeId, String status);

    @Query("SELECT COUNT(l) FROM Leave l WHERE l.employeeId = :employeeId AND l.status = :status")
    long countByEmployeeIdAndStatus(@Param("employeeId") Long employeeId, @Param("status") String status);
}