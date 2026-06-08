package com.mediation.controller;

import com.mediation.entity.JointMediationApplication;
import com.mediation.entity.JointMediationApplication.ApplicationStatus;
import com.mediation.entity.ResolutionItem;
import com.mediation.entity.ResolutionItem.ResolutionStatus;
import com.mediation.repository.JointMediationApplicationRepository;
import com.mediation.repository.ResolutionItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/joint-mediation/resolutions")
@RequiredArgsConstructor
public class ResolutionItemController {

    private final ResolutionItemRepository resolutionRepository;
    private final JointMediationApplicationRepository applicationRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ResolutionItem resolution) {
        if (resolution.getMeetingId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "会议ID不能为空"));
        }
        if (resolution.getApplicationId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "联动申请ID不能为空"));
        }
        if (resolution.getResolutionContent() == null || resolution.getResolutionContent().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "决议内容不能为空"));
        }

        ResolutionItem saved = resolutionRepository.save(resolution);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/by-meeting/{meetingId}")
    public ResponseEntity<?> getByMeetingId(@PathVariable Long meetingId) {
        List<ResolutionItem> resolutions = resolutionRepository.findByMeetingId(meetingId);
        return ResponseEntity.ok(resolutions);
    }

    @GetMapping("/by-application/{applicationId}")
    public ResponseEntity<?> getByApplicationId(@PathVariable Long applicationId) {
        List<ResolutionItem> resolutions = resolutionRepository.findByApplicationId(applicationId);
        return ResponseEntity.ok(resolutions);
    }

    @GetMapping("/by-dept/{deptId}")
    public ResponseEntity<?> getByDeptId(@PathVariable Long deptId) {
        List<ResolutionItem> resolutions = resolutionRepository.findByResponsibleDeptId(deptId);
        return ResponseEntity.ok(resolutions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<ResolutionItem> resolutionOpt = resolutionRepository.findById(id);
        if (resolutionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(resolutionOpt.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ResolutionItem resolution) {
        Optional<ResolutionItem> resolutionOpt = resolutionRepository.findById(id);
        if (resolutionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ResolutionItem existing = resolutionOpt.get();
        if (resolution.getResolutionContent() != null) {
            existing.setResolutionContent(resolution.getResolutionContent());
        }
        if (resolution.getResponsibleDeptId() != null) {
            existing.setResponsibleDeptId(resolution.getResponsibleDeptId());
        }
        if (resolution.getResponsibleDeptName() != null) {
            existing.setResponsibleDeptName(resolution.getResponsibleDeptName());
        }
        if (resolution.getDeadline() != null) {
            existing.setDeadline(resolution.getDeadline());
        }

        ResolutionItem saved = resolutionRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Long id) {
        Optional<ResolutionItem> resolutionOpt = resolutionRepository.findById(id);
        if (resolutionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ResolutionItem resolution = resolutionOpt.get();
        if (resolution.getStatus() != ResolutionStatus.待接收) {
            return ResponseEntity.badRequest().body(Map.of("error", "只有待接收状态才能确认接收"));
        }

        resolution.setStatus(ResolutionStatus.执行中);
        ResolutionItem saved = resolutionRepository.save(resolution);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<?> complete(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String completionNote = body.get("completionNote");

        Optional<ResolutionItem> resolutionOpt = resolutionRepository.findById(id);
        if (resolutionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ResolutionItem resolution = resolutionOpt.get();
        if (resolution.getStatus() != ResolutionStatus.执行中 && resolution.getStatus() != ResolutionStatus.已逾期) {
            return ResponseEntity.badRequest().body(Map.of("error", "只有执行中或已逾期状态才能完成"));
        }

        resolution.setStatus(ResolutionStatus.已完成);
        resolution.setCompletionNote(completionNote);
        resolution.setCompletedAt(LocalDateTime.now());

        ResolutionItem saved = resolutionRepository.save(resolution);

        checkAllResolutionsCompleted(resolution.getApplicationId());

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/remind")
    public ResponseEntity<?> remind(@PathVariable Long id) {
        Optional<ResolutionItem> resolutionOpt = resolutionRepository.findById(id);
        if (resolutionOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ResolutionItem resolution = resolutionOpt.get();
        if (resolution.getStatus() == ResolutionStatus.已完成) {
            return ResponseEntity.badRequest().body(Map.of("error", "已完成的决议无需催办"));
        }

        resolution.setReminderCount(resolution.getReminderCount() + 1);
        ResolutionItem saved = resolutionRepository.save(resolution);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!resolutionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        resolutionRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    private void checkAllResolutionsCompleted(Long applicationId) {
        List<ResolutionItem> allResolutions = resolutionRepository.findByApplicationId(applicationId);
        if (allResolutions.isEmpty()) {
            return;
        }

        boolean allCompleted = allResolutions.stream()
                .allMatch(r -> r.getStatus() == ResolutionStatus.已完成);

        if (allCompleted) {
            Optional<JointMediationApplication> appOpt = applicationRepository.findById(applicationId);
            if (appOpt.isPresent()) {
                JointMediationApplication app = appOpt.get();
                if (app.getStatus() == ApplicationStatus.联动中) {
                    app.setStatus(ApplicationStatus.已完成);
                    applicationRepository.save(app);
                }
            }
        }
    }
}
