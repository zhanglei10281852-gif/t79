package com.mediation.repository;

import com.mediation.entity.JointMediationNotification;
import com.mediation.entity.JointMediationNotification.FeedbackStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JointMediationNotificationRepository extends JpaRepository<JointMediationNotification, Long> {

    List<JointMediationNotification> findByApplicationId(Long applicationId);

    List<JointMediationNotification> findByDeptId(Long deptId);

    List<JointMediationNotification> findByApplicationIdAndDeptId(Long applicationId, Long deptId);

    long countByFeedbackStatus(FeedbackStatus feedbackStatus);

    long countByApplicationIdAndFeedbackStatus(Long applicationId, FeedbackStatus feedbackStatus);

    @Query("SELECT COUNT(DISTINCT n.deptId) FROM JointMediationNotification n WHERE n.feedbackStatus = '已接受'")
    long countDistinctAcceptedDepts();

    @Query("SELECT n.deptId, n.deptName, COUNT(n) FROM JointMediationNotification n WHERE n.feedbackStatus = '已接受' GROUP BY n.deptId, n.deptName ORDER BY COUNT(n) DESC")
    List<Object[]> countByDeptOrderByCountDesc();
}
