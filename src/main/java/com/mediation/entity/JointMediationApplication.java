package com.mediation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "joint_mediation_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JointMediationApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dispute_id", nullable = false)
    private Long disputeId;

    @Column(name = "applicant_id", nullable = false)
    private Long applicantId;

    @Column(name = "applicant_name")
    private String applicantName;

    @ElementCollection
    @CollectionTable(name = "application_depts", joinColumns = @JoinColumn(name = "application_id"))
    @Column(name = "dept_id")
    private List<Long> requestedDeptIds;

    @Column(name = "joint_reason", columnDefinition = "TEXT", nullable = false)
    private String jointReason;

    @Column(name = "assist_items", columnDefinition = "TEXT", nullable = false)
    private String assistItems;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(name = "approver_id")
    private Long approverId;

    @Column(name = "approver_name")
    private String approverName;

    @Column(name = "approval_opinion", columnDefinition = "TEXT")
    private String approvalOpinion;

    @ElementCollection
    @CollectionTable(name = "approved_depts", joinColumns = @JoinColumn(name = "application_id"))
    @Column(name = "dept_id")
    private List<Long> approvedDeptIds;

    @Column(name = "reply_deadline")
    private LocalDateTime replyDeadline;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = ApplicationStatus.待审批;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum ApplicationStatus {
        待审批, 已批准, 已驳回, 联动中, 已完成
    }
}
