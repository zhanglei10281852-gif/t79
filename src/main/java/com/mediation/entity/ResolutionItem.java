package com.mediation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "resolution_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolutionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "meeting_id", nullable = false)
    private Long meetingId;

    @Column(name = "application_id", nullable = false)
    private Long applicationId;

    @Column(name = "resolution_content", columnDefinition = "TEXT", nullable = false)
    private String resolutionContent;

    @Column(name = "responsible_dept_id")
    private Long responsibleDeptId;

    @Column(name = "responsible_dept_name")
    private String responsibleDeptName;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResolutionStatus status;

    @Column(name = "completion_note", columnDefinition = "TEXT")
    private String completionNote;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "reminder_count")
    private Integer reminderCount = 0;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = ResolutionStatus.待接收;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum ResolutionStatus {
        待接收, 执行中, 已完成, 已逾期
    }
}
