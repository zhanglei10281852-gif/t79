package com.mediation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "joint_mediation_notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JointMediationNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "dept_id", nullable = false)
    private Long deptId;

    @Column(name = "dept_name")
    private String deptName;

    @Column(name = "case_summary", columnDefinition = "TEXT")
    private String caseSummary;

    @Column(name = "assist_requirements", columnDefinition = "TEXT")
    private String assistRequirements;

    @Column(name = "cooperation_requirements", columnDefinition = "TEXT")
    private String cooperationRequirements;

    @Column(name = "reply_deadline")
    private LocalDateTime replyDeadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_status", nullable = false)
    private FeedbackStatus feedbackStatus;

    @Column(name = "feedback_reason", columnDefinition = "TEXT")
    private String feedbackReason;

    @Column(name = "feedback_time")
    private LocalDateTime feedbackTime;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.feedbackStatus == null) {
            this.feedbackStatus = FeedbackStatus.待反馈;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum FeedbackStatus {
        待反馈, 已接受, 已拒绝, 需补充信息
    }
}
