package com.mediation.repository;

import com.mediation.entity.JointMediationApplication;
import com.mediation.entity.JointMediationApplication.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JointMediationApplicationRepository extends JpaRepository<JointMediationApplication, Long> {

    Page<JointMediationApplication> findByStatus(ApplicationStatus status, Pageable pageable);

    Page<JointMediationApplication> findByDisputeId(Long disputeId, Pageable pageable);

    Page<JointMediationApplication> findByApplicantId(Long applicantId, Pageable pageable);

    List<JointMediationApplication> findByDisputeId(Long disputeId);

    long countByStatus(ApplicationStatus status);

    @Query("SELECT COUNT(j) FROM JointMediationApplication j WHERE j.status = :status AND j.createdAt >= :startDate")
    long countByStatusAndCreatedAtAfter(@Param("status") ApplicationStatus status, @Param("startDate") java.time.LocalDateTime startDate);

    @Query("SELECT j FROM JointMediationApplication j WHERE j.status = '已完成'")
    List<JointMediationApplication> findAllCompleted();
}
