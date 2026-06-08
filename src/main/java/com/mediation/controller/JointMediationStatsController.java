package com.mediation.controller;

import com.mediation.entity.Dispute.DisputeStatus;
import com.mediation.entity.JointMediationApplication;
import com.mediation.entity.JointMediationApplication.ApplicationStatus;
import com.mediation.entity.JointMediationNotification.FeedbackStatus;
import com.mediation.entity.JointMediationEvaluation.ResolutionResult;
import com.mediation.entity.ResolutionItem.ResolutionStatus;
import com.mediation.repository.DisputeRepository;
import com.mediation.repository.JointMediationApplicationRepository;
import com.mediation.repository.JointMediationEvaluationRepository;
import com.mediation.repository.JointMediationNotificationRepository;
import com.mediation.repository.ResolutionItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/joint-mediation/stats")
@RequiredArgsConstructor
public class JointMediationStatsController {

    private final JointMediationApplicationRepository applicationRepository;
    private final JointMediationNotificationRepository notificationRepository;
    private final JointMediationEvaluationRepository evaluationRepository;
    private final ResolutionItemRepository resolutionRepository;
    private final DisputeRepository disputeRepository;

    @GetMapping("/overview")
    public ResponseEntity<?> getOverviewStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long totalApplications = applicationRepository.count();
        stats.put("totalApplications", totalApplications);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            byStatus.put(status.name(), applicationRepository.countByStatus(status));
        }
        stats.put("applicationsByStatus", byStatus);

        long totalDisputes = disputeRepository.count();
        double jointMediationRatio = totalDisputes > 0 ? (double) totalApplications / totalDisputes * 100 : 0;
        stats.put("jointMediationRatio", Math.round(jointMediationRatio * 100) / 100.0);
        stats.put("jointMediationRatioPercent", Math.round(jointMediationRatio) + "%");

        long jointSuccessCount = evaluationRepository.countSuccessful();
        long totalEvaluated = evaluationRepository.count();
        double jointSuccessRate = totalEvaluated > 0 ? (double) jointSuccessCount / totalEvaluated * 100 : 0;
        stats.put("jointSuccessRate", Math.round(jointSuccessRate * 100) / 100.0);
        stats.put("jointSuccessRatePercent", Math.round(jointSuccessRate) + "%");

        long normalSuccessCount = disputeRepository.countByStatus(DisputeStatus.调解成功);
        long normalClosedCount = disputeRepository.countByStatus(DisputeStatus.调解成功)
                + disputeRepository.countByStatus(DisputeStatus.调解失败);
        double normalSuccessRate = normalClosedCount > 0 ? (double) normalSuccessCount / normalClosedCount * 100 : 0;
        stats.put("normalSuccessRate", Math.round(normalSuccessRate * 100) / 100.0);
        stats.put("normalSuccessRatePercent", Math.round(normalSuccessRate) + "%");

        double avgCycle = calculateAverageCycle();
        stats.put("averageCycleDays", Math.round(avgCycle * 10) / 10.0);

        long totalResolutions = resolutionRepository.count();
        long completedResolutions = resolutionRepository.countCompleted();
        double completionRate = totalResolutions > 0 ? (double) completedResolutions / totalResolutions * 100 : 0;
        stats.put("resolutionCompletionRate", Math.round(completionRate * 100) / 100.0);
        stats.put("resolutionCompletionRatePercent", Math.round(completionRate) + "%");

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dept-participation-ranking")
    public ResponseEntity<?> getDeptParticipationRanking() {
        List<Object[]> results = notificationRepository.countByDeptOrderByCountDesc();
        List<Map<String, Object>> ranking = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("deptId", row[0]);
            item.put("deptName", row[1]);
            item.put("participationCount", row[2]);
            ranking.add(item);
        }

        return ResponseEntity.ok(ranking);
    }

    @GetMapping("/dept-cooperation-ranking")
    public ResponseEntity<?> getDeptCooperationRanking() {
        List<Object[]> results = evaluationRepository.findAvgScoreByDeptOrderByScoreDesc();
        List<Map<String, Object>> ranking = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("deptId", row[0]);
            item.put("deptName", row[1]);
            Double avgScore = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
            item.put("avgCooperationScore", Math.round(avgScore * 100) / 100.0);
            ranking.add(item);
        }

        return ResponseEntity.ok(ranking);
    }

    @GetMapping("/resolution-completion-by-dept")
    public ResponseEntity<?> getResolutionCompletionByDept() {
        List<Object[]> results = resolutionRepository.countCompletionByDept();
        List<Map<String, Object>> list = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("deptId", row[0]);
            item.put("deptName", row[1]);
            long completed = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            long total = row[3] != null ? ((Number) row[3]).longValue() : 0L;
            item.put("completedCount", completed);
            item.put("totalCount", total);
            double rate = total > 0 ? (double) completed / total * 100 : 0;
            item.put("completionRate", Math.round(rate * 100) / 100.0);
            item.put("completionRatePercent", Math.round(rate) + "%");
            list.add(item);
        }

        return ResponseEntity.ok(list);
    }

    @GetMapping("/feedback-stats")
    public ResponseEntity<?> getFeedbackStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (FeedbackStatus status : FeedbackStatus.values()) {
            byStatus.put(status.name(), notificationRepository.countByFeedbackStatus(status));
        }
        stats.put("byFeedbackStatus", byStatus);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/resolution-stats")
    public ResponseEntity<?> getResolutionStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ResolutionStatus status : ResolutionStatus.values()) {
            byStatus.put(status.name(), resolutionRepository.countByStatus(status));
        }
        stats.put("byResolutionStatus", byStatus);

        long total = resolutionRepository.count();
        long completed = resolutionRepository.countCompleted();
        double completionRate = total > 0 ? (double) completed / total * 100 : 0;
        stats.put("totalResolutions", total);
        stats.put("completedResolutions", completed);
        stats.put("completionRate", Math.round(completionRate * 100) / 100.0);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/evaluation-stats")
    public ResponseEntity<?> getEvaluationStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        Map<String, Long> byResult = new LinkedHashMap<>();
        for (ResolutionResult result : ResolutionResult.values()) {
            byResult.put(result.name(), evaluationRepository.countByResolutionResult(result));
        }
        stats.put("byResolutionResult", byResult);

        long totalEvaluated = evaluationRepository.count();
        long successCount = evaluationRepository.countSuccessful();
        double successRate = totalEvaluated > 0 ? (double) successCount / totalEvaluated * 100 : 0;
        stats.put("successRate", Math.round(successRate * 100) / 100.0);

        return ResponseEntity.ok(stats);
    }

    private double calculateAverageCycle() {
        List<JointMediationApplication> completedApps = applicationRepository.findAllCompleted();
        if (completedApps.isEmpty()) {
            return 0.0;
        }

        double totalDays = 0;
        int count = 0;

        for (JointMediationApplication app : completedApps) {
            if (app.getCreatedAt() != null && app.getUpdatedAt() != null) {
                Duration duration = Duration.between(app.getCreatedAt(), app.getUpdatedAt());
                totalDays += duration.toDays();
                count++;
            }
        }

        return count > 0 ? totalDays / count : 0.0;
    }
}
