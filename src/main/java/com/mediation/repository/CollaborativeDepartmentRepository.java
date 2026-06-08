package com.mediation.repository;

import com.mediation.entity.CollaborativeDepartment;
import com.mediation.entity.CollaborativeDepartment.DeptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CollaborativeDepartmentRepository extends JpaRepository<CollaborativeDepartment, Long> {

    Page<CollaborativeDepartment> findByStatus(DeptStatus status, Pageable pageable);

    List<CollaborativeDepartment> findByStatus(DeptStatus status);

    @Query("SELECT d FROM CollaborativeDepartment d WHERE d.deptName LIKE %:keyword%")
    Page<CollaborativeDepartment> searchByName(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT d FROM CollaborativeDepartment d JOIN d.assistDisputeTypes t WHERE t = :disputeType")
    List<CollaborativeDepartment> findByAssistDisputeType(@Param("disputeType") String disputeType);
}
