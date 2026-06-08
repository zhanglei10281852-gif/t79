package com.mediation.controller;

import com.mediation.entity.CollaborativeDepartment;
import com.mediation.entity.CollaborativeDepartment.DeptStatus;
import com.mediation.repository.CollaborativeDepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/collaborative-departments")
@RequiredArgsConstructor
public class CollaborativeDepartmentController {

    private final CollaborativeDepartmentRepository departmentRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody CollaborativeDepartment dept) {
        if (dept.getDeptName() == null || dept.getDeptName().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "部门名称不能为空"));
        }
        CollaborativeDepartment saved = departmentRepository.save(dept);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<Page<CollaborativeDepartment>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<CollaborativeDepartment> result;

        if (keyword != null && !keyword.isEmpty()) {
            result = departmentRepository.searchByName(keyword, pageable);
        } else if (status != null && !status.isEmpty()) {
            DeptStatus ds = DeptStatus.valueOf(status);
            result = departmentRepository.findByStatus(ds, pageable);
        } else {
            result = departmentRepository.findAll(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/all")
    public ResponseEntity<?> listAll(@RequestParam(required = false) String status) {
        List<CollaborativeDepartment> result;
        if (status != null && !status.isEmpty()) {
            DeptStatus ds = DeptStatus.valueOf(status);
            result = departmentRepository.findByStatus(ds);
        } else {
            result = departmentRepository.findAll();
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<CollaborativeDepartment> deptOpt = departmentRepository.findById(id);
        if (deptOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(deptOpt.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CollaborativeDepartment dept) {
        Optional<CollaborativeDepartment> deptOpt = departmentRepository.findById(id);
        if (deptOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CollaborativeDepartment existing = deptOpt.get();
        if (dept.getDeptName() != null) {
            existing.setDeptName(dept.getDeptName());
        }
        if (dept.getContactPerson() != null) {
            existing.setContactPerson(dept.getContactPerson());
        }
        if (dept.getContactPhone() != null) {
            existing.setContactPhone(dept.getContactPhone());
        }
        if (dept.getAssistDisputeTypes() != null) {
            existing.setAssistDisputeTypes(dept.getAssistDisputeTypes());
        }
        if (dept.getDescription() != null) {
            existing.setDescription(dept.getDescription());
        }
        if (dept.getStatus() != null) {
            existing.setStatus(dept.getStatus());
        }

        CollaborativeDepartment updated = departmentRepository.save(existing);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!departmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        departmentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        if (status == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "状态不能为空"));
        }

        Optional<CollaborativeDepartment> deptOpt = departmentRepository.findById(id);
        if (deptOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CollaborativeDepartment dept = deptOpt.get();
        dept.setStatus(DeptStatus.valueOf(status));
        departmentRepository.save(dept);

        return ResponseEntity.ok(dept);
    }

    @GetMapping("/by-dispute-type/{disputeType}")
    public ResponseEntity<?> getByDisputeType(@PathVariable String disputeType) {
        List<CollaborativeDepartment> depts = departmentRepository.findByAssistDisputeType(disputeType);
        return ResponseEntity.ok(depts);
    }
}
