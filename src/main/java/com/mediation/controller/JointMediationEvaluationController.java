package com.mediation.controller;

import com.mediation.entity.JointMediationEvaluation;
import com.mediation.entity.JointMediationEvaluation.ResolutionResult;
import com.mediation.repository.JointMediationEvaluationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/joint-mediation/evaluations")
@RequiredArgsConstructor
public class JointMediationEvaluationController {

    private final JointMediationEvaluationRepository evaluationRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody JointMediationEvaluation evaluation) {
        if (evaluation.getApplicationId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "联动申请ID不能为空"));
        }
        if (evaluation.getDisputeId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "纠纷案件ID不能为空"));
        }
        if (evaluation.getResolutionResult() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "纠纷化解结果不能为空"));
        }
        if (evaluation.getDeptId() != null && (evaluation.getCooperationScore() == null
                || evaluation.getCooperationScore() < 1 || evaluation.getCooperationScore() > 5)) {
            return ResponseEntity.badRequest().body(Map.of("error", "配合度评分必须在1-5分之间"));
        }

        JointMediationEvaluation saved = evaluationRepository.save(evaluation);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/by-application/{applicationId}")
    public ResponseEntity<?> getByApplicationId(@PathVariable Long applicationId) {
        Optional<JointMediationEvaluation> evaluation = evaluationRepository.findByApplicationId(applicationId);
        if (evaluation.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(evaluation.get());
    }

    @GetMapping("/by-dispute/{disputeId}")
    public ResponseEntity<?> getByDisputeId(@PathVariable Long disputeId) {
        List<JointMediationEvaluation> evaluations = evaluationRepository.findByDisputeId(disputeId);
        return ResponseEntity.ok(evaluations);
    }

    @GetMapping("/by-dept/{deptId}")
    public ResponseEntity<?> getByDeptId(@PathVariable Long deptId) {
        List<JointMediationEvaluation> evaluations = evaluationRepository.findByDeptId(deptId);
        return ResponseEntity.ok(evaluations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<JointMediationEvaluation> evaluationOpt = evaluationRepository.findById(id);
        if (evaluationOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(evaluationOpt.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody JointMediationEvaluation evaluation) {
        Optional<JointMediationEvaluation> evaluationOpt = evaluationRepository.findById(id);
        if (evaluationOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMediationEvaluation existing = evaluationOpt.get();
        if (evaluation.getResolutionResult() != null) {
            existing.setResolutionResult(evaluation.getResolutionResult());
        }
        if (evaluation.getCooperationScore() != null) {
            if (evaluation.getCooperationScore() < 1 || evaluation.getCooperationScore() > 5) {
                return ResponseEntity.badRequest().body(Map.of("error", "配合度评分必须在1-5分之间"));
            }
            existing.setCooperationScore(evaluation.getCooperationScore());
        }
        if (evaluation.getExperienceSummary() != null) {
            existing.setExperienceSummary(evaluation.getExperienceSummary());
        }

        JointMediationEvaluation saved = evaluationRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!evaluationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        evaluationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
