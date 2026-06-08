package com.mediation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "joint_mediation_evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JointMediationEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "dispute_id", nullable = false)
    private Long disputeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "resolution_result", nullable = false)
    private ResolutionResult resolutionResult;

    @Column(name = "dept_id")
    private Long deptId;

    @Column(name = "dept_name")
    private String deptName;

    @Column(name = "cooperation_score")
    private Integer cooperationScore;

    @Column(name = "experience_summary", columnDefinition = "TEXT")
    private String experienceSummary;

    @Column(name = "evaluator_id")
    private Long evaluatorId;

    @Column(name = "evaluator_name")
    private String evaluatorName;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public enum ResolutionResult {
        成功, 部分化解, 未化解
    }
}
