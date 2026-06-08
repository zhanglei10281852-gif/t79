package com.mediation.repository;

import com.mediation.entity.ResolutionItem;
import com.mediation.entity.ResolutionItem.ResolutionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResolutionItemRepository extends JpaRepository<ResolutionItem, Long> {

    List<ResolutionItem> findByMeetingId(Long meetingId);

    List<ResolutionItem> findByApplicationId(Long applicationId);

    List<ResolutionItem> findByResponsibleDeptId(Long deptId);

    long countByStatus(ResolutionStatus status);

    long countByApplicationIdAndStatus(Long applicationId, ResolutionStatus status);

    @Query("SELECT r.responsibleDeptId, r.responsibleDeptName, " +
            "SUM(CASE WHEN r.status = '已完成' THEN 1 ELSE 0 END) as completed, " +
            "COUNT(r) as total " +
            "FROM ResolutionItem r " +
            "GROUP BY r.responsibleDeptId, r.responsibleDeptName")
    List<Object[]> countCompletionByDept();

    @Query("SELECT COUNT(r) FROM ResolutionItem r WHERE r.status = '已完成'")
    long countCompleted();
}
