package com.mediation.controller;

import com.mediation.entity.JointMediationNotification;
import com.mediation.entity.JointMediationNotification.FeedbackStatus;
import com.mediation.repository.JointMediationNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/joint-mediation/notifications")
@RequiredArgsConstructor
public class JointMediationNotificationController {

    private final JointMediationNotificationRepository notificationRepository;

    @GetMapping("/by-application/{applicationId}")
    public ResponseEntity<?> getByApplicationId(@PathVariable Long applicationId) {
        List<JointMediationNotification> notifications = notificationRepository.findByApplicationId(applicationId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/by-dept/{deptId}")
    public ResponseEntity<?> getByDeptId(@PathVariable Long deptId) {
        List<JointMediationNotification> notifications = notificationRepository.findByDeptId(deptId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<JointMediationNotification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(notificationOpt.get());
    }

    @PutMapping("/{id}/feedback")
    public ResponseEntity<?> feedback(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String statusStr = (String) body.get("status");
        String reason = (String) body.get("reason");

        if (statusStr == null || statusStr.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "反馈状态不能为空"));
        }

        FeedbackStatus feedbackStatus;
        try {
            feedbackStatus = FeedbackStatus.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "无效的反馈状态"));
        }

        Optional<JointMediationNotification> notificationOpt = notificationRepository.findById(id);
        if (notificationOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationNotification notification = notificationOpt.get();
        notification.setFeedbackStatus(feedbackStatus);
        notification.setFeedbackReason(reason);
        notification.setFeedbackTime(LocalDateTime.now());

        JointMediationNotification saved = notificationRepository.save(notification);
        return ResponseEntity.ok(saved);
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody JointMediationNotification notification) {
        if (notification.getApplicationId() == null || notification.getDeptId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "申请ID和部门ID不能为空"));
        }
        JointMediationNotification saved = notificationRepository.save(notification);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody JointMediationNotification notification) {
        Optional<JointMediationNotification> existingOpt = notificationRepository.findById(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationNotification existing = existingOpt.get();
        if (notification.getCaseSummary() != null) {
            existing.setCaseSummary(notification.getCaseSummary());
        }
        if (notification.getAssistRequirements() != null) {
            existing.setAssistRequirements(notification.getAssistRequirements());
        }
        if (notification.getCooperationRequirements() != null) {
            existing.setCooperationRequirements(notification.getCooperationRequirements());
        }
        if (notification.getReplyDeadline() != null) {
            existing.setReplyDeadline(notification.getReplyDeadline());
        }

        JointMediationNotification saved = notificationRepository.save(existing);
        return ResponseEntity.ok(saved);
    }
}
