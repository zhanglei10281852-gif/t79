package com.mediation.controller;

import com.mediation.entity.CollaborativeDepartment;
import com.mediation.entity.Dispute;
import com.mediation.entity.JointMediationApplication;
import com.mediation.entity.JointMediationApplication.ApplicationStatus;
import com.mediation.entity.JointMediationNotification;
import com.mediation.repository.CollaborativeDepartmentRepository;
import com.mediation.repository.DisputeRepository;
import com.mediation.repository.JointMediationApplicationRepository;
import com.mediation.repository.JointMediationNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/joint-mediation/applications")
@RequiredArgsConstructor
public class JointMediationApplicationController {

    private final JointMediationApplicationRepository applicationRepository;
    private final DisputeRepository disputeRepository;
    private final CollaborativeDepartmentRepository departmentRepository;
    private final JointMediationNotificationRepository notificationRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body) {
        Long disputeId = body.get("disputeId") != null ? Long.valueOf(body.get("disputeId").toString()) : null;
        Long applicantId = body.get("applicantId") != null ? Long.valueOf(body.get("applicantId").toString()) : null;
        String applicantName = (String) body.get("applicantName");
        @SuppressWarnings("unchecked")
        List<Number> deptIdsRaw = (List<Number>) body.get("requestedDeptIds");
        List<Long> requestedDeptIds = new ArrayList<>();
        if (deptIdsRaw != null) {
            for (Number id : deptIdsRaw) {
                requestedDeptIds.add(id.longValue());
            }
        }
        String jointReason = (String) body.get("jointReason");
        String assistItems = (String) body.get("assistItems");

        if (disputeId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "关联案件ID不能为空"));
        }
        if (applicantId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "申请人ID不能为空"));
        }
        if (requestedDeptIds == null || requestedDeptIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "申请联动的部门不能为空"));
        }
        if (jointReason == null || jointReason.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "联动原因不能为空"));
        }
        if (assistItems == null || assistItems.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "需要协助的事项不能为空"));
        }

        Optional<Dispute> disputeOpt = disputeRepository.findById(disputeId);
        if (disputeOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "关联案件不存在"));
        }

        JointMediationApplication application = JointMediationApplication.builder()
                .disputeId(disputeId)
                .applicantId(applicantId)
                .applicantName(applicantName)
                .requestedDeptIds(requestedDeptIds)
                .jointReason(jointReason)
                .assistItems(assistItems)
                .status(ApplicationStatus.待审批)
                .build();

        JointMediationApplication saved = applicationRepository.save(application);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<Page<JointMediationApplication>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long disputeId,
            @RequestParam(required = false) Long applicantId) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<JointMediationApplication> result;

        if (status != null && !status.isEmpty()) {
            ApplicationStatus as = ApplicationStatus.valueOf(status);
            result = applicationRepository.findByStatus(as, pageable);
        } else if (disputeId != null) {
            result = applicationRepository.findByDisputeId(disputeId, pageable);
        } else if (applicantId != null) {
            result = applicationRepository.findByApplicantId(applicantId, pageable);
        } else {
            result = applicationRepository.findAll(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<JointMediationApplication> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationApplication app = appOpt.get();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", app.getId());
        response.put("disputeId", app.getDisputeId());
        response.put("applicantId", app.getApplicantId());
        response.put("applicantName", app.getApplicantName());
        response.put("requestedDeptIds", app.getRequestedDeptIds());
        response.put("jointReason", app.getJointReason());
        response.put("assistItems", app.getAssistItems());
        response.put("status", app.getStatus());
        response.put("approverId", app.getApproverId());
        response.put("approverName", app.getApproverName());
        response.put("approvalOpinion", app.getApprovalOpinion());
        response.put("approvedDeptIds", app.getApprovedDeptIds());
        response.put("replyDeadline", app.getReplyDeadline());
        response.put("createdAt", app.getCreatedAt());
        response.put("updatedAt", app.getUpdatedAt());

        disputeRepository.findById(app.getDisputeId()).ifPresent(dispute -> {
            response.put("caseNo", dispute.getCaseNo());
            response.put("disputeType", dispute.getDisputeType());
            response.put("applicantName_case", dispute.getApplicantName());
        });

        if (app.getRequestedDeptIds() != null) {
            List<Map<String, Object>> deptList = new ArrayList<>();
            for (Long deptId : app.getRequestedDeptIds()) {
                departmentRepository.findById(deptId).ifPresent(dept -> {
                    Map<String, Object> deptMap = new LinkedHashMap<>();
                    deptMap.put("id", dept.getId());
                    deptMap.put("deptName", dept.getDeptName());
                    deptMap.put("contactPerson", dept.getContactPerson());
                    deptMap.put("contactPhone", dept.getContactPhone());
                    deptList.add(deptMap);
                });
            }
            response.put("requestedDepts", deptList);
        }

        if (app.getApprovedDeptIds() != null) {
            List<Map<String, Object>> approvedDeptList = new ArrayList<>();
            for (Long deptId : app.getApprovedDeptIds()) {
                departmentRepository.findById(deptId).ifPresent(dept -> {
                    Map<String, Object> deptMap = new LinkedHashMap<>();
                    deptMap.put("id", dept.getId());
                    deptMap.put("deptName", dept.getDeptName());
                    deptMap.put("contactPerson", dept.getContactPerson());
                    deptMap.put("contactPhone", dept.getContactPhone());
                    approvedDeptList.add(deptMap);
                });
            }
            response.put("approvedDepts", approvedDeptList);
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long approverId = body.get("approverId") != null ? Long.valueOf(body.get("approverId").toString()) : null;
        String approverName = (String) body.get("approverName");
        String approvalOpinion = (String) body.get("approvalOpinion");
        @SuppressWarnings("unchecked")
        List<Number> approvedDeptIdsRaw = (List<Number>) body.get("approvedDeptIds");
        List<Long> approvedDeptIds = new ArrayList<>();
        if (approvedDeptIdsRaw != null) {
            for (Number did : approvedDeptIdsRaw) {
                approvedDeptIds.add(did.longValue());
            }
        }
        Object replyDeadlineObj = body.get("replyDeadline");
        LocalDateTime replyDeadline = null;
        if (replyDeadlineObj != null) {
            replyDeadline = LocalDateTime.parse(replyDeadlineObj.toString());
        }

        Optional<JointMediationApplication> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationApplication app = appOpt.get();
        if (app.getStatus() != ApplicationStatus.待审批) {
            return ResponseEntity.badRequest().body(Map.of("error", "只有待审批的申请才能审批"));
        }

        if (approvedDeptIds == null || approvedDeptIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "批准的部门列表不能为空"));
        }

        app.setStatus(ApplicationStatus.已批准);
        app.setApproverId(approverId);
        app.setApproverName(approverName);
        app.setApprovalOpinion(approvalOpinion);
        app.setApprovedDeptIds(approvedDeptIds);
        app.setReplyDeadline(replyDeadline);

        JointMediationApplication saved = applicationRepository.save(app);

        Optional<Dispute> disputeOpt = disputeRepository.findById(app.getDisputeId());
        String caseSummary = "";
        if (disputeOpt.isPresent()) {
            Dispute d = disputeOpt.get();
            caseSummary = "案件编号：" + d.getCaseNo() + "\n纠纷类型：" + d.getDisputeType() +
                    "\n申请人：" + d.getApplicantName() + "\n纠纷描述：" + d.getDescription();
        }

        for (Long deptId : approvedDeptIds) {
            Optional<CollaborativeDepartment> deptOpt = departmentRepository.findById(deptId);
            JointMediationNotification notification = JointMediationNotification.builder()
                    .applicationId(app.getId())
                    .deptId(deptId)
                    .deptName(deptOpt.map(CollaborativeDepartment::getDeptName).orElse(""))
                    .caseSummary(caseSummary)
                    .assistRequirements(app.getAssistItems())
                    .cooperationRequirements("请在回复截止日期前反馈是否能够配合本次联动调解工作。")
                    .replyDeadline(replyDeadline)
                    .build();
            notificationRepository.save(notification);
        }

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Long approverId = body.get("approverId") != null ? Long.valueOf(body.get("approverId").toString()) : null;
        String approverName = (String) body.get("approverName");
        String approvalOpinion = (String) body.get("approvalOpinion");

        Optional<JointMediationApplication> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationApplication app = appOpt.get();
        if (app.getStatus() != ApplicationStatus.待审批) {
            return ResponseEntity.badRequest().body(Map.of("error", "只有待审批的申请才能审批"));
        }

        app.setStatus(ApplicationStatus.已驳回);
        app.setApproverId(approverId);
        app.setApproverName(approverName);
        app.setApprovalOpinion(approvalOpinion);

        JointMediationApplication saved = applicationRepository.save(app);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<?> startJointMediation(@PathVariable Long id) {
        Optional<JointMediationApplication> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationApplication app = appOpt.get();
        if (app.getStatus() != ApplicationStatus.已批准) {
            return ResponseEntity.badRequest().body(Map.of("error", "只有已批准的申请才能开始联动调处"));
        }

        app.setStatus(ApplicationStatus.联动中);
        JointMediationApplication saved = applicationRepository.save(app);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<?> complete(@PathVariable Long id) {
        Optional<JointMediationApplication> appOpt = applicationRepository.findById(id);
        if (appOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationApplication app = appOpt.get();
        if (app.getStatus() != ApplicationStatus.联动中) {
            return ResponseEntity.badRequest().body(Map.of("error", "只有联动中的申请才能完成"));
        }

        app.setStatus(ApplicationStatus.已完成);
        JointMediationApplication saved = applicationRepository.save(app);
        return ResponseEntity.ok(saved);
    }
}
