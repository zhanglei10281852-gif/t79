package com.mediation.repository;

import com.mediation.entity.JointMediationEvaluation;
import com.mediation.entity.JointMediationEvaluation.ResolutionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JointMediationEvaluationRepository extends JpaRepository<JointMediationEvaluation, Long> {

    Optional<JointMediationEvaluation> findByApplicationId(Long applicationId);

    List<JointMediationEvaluation> findByDisputeId(Long disputeId);

    List<JointMediationEvaluation> findByDeptId(Long deptId);

    long countByResolutionResult(ResolutionResult result);

    @Query("SELECT AVG(e.cooperationScore) FROM JointMediationEvaluation e WHERE e.deptId = :deptId")
    Double findAvgCooperationScoreByDeptId(@Param("deptId") Long deptId);

    @Query("SELECT e.deptId, e.deptName, AVG(e.cooperationScore) as avgScore " +
            "FROM JointMediationEvaluation e " +
            "WHERE e.deptId IS NOT NULL AND e.cooperationScore IS NOT NULL " +
            "GROUP BY e.deptId, e.deptName " +
            "ORDER BY avgScore DESC")
    List<Object[]> findAvgScoreByDeptOrderByScoreDesc();

    @Query("SELECT COUNT(e) FROM JointMediationEvaluation e WHERE e.resolutionResult = '成功'")
    long countSuccessful();
}
