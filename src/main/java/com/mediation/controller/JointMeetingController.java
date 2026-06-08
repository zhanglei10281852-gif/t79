package com.mediation.controller;

import com.mediation.entity.JointMeeting;
import com.mediation.repository.JointMeetingRepository;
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
@RequestMapping("/api/joint-mediation/meetings")
@RequiredArgsConstructor
public class JointMeetingController {

    private final JointMeetingRepository meetingRepository;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody JointMeeting meeting) {
        if (meeting.getApplicationId() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "联动申请ID不能为空"));
        }
        if (meeting.getMeetingDate() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "会议日期不能为空"));
        }

        JointMeeting saved = meetingRepository.save(meeting);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/by-application/{applicationId}")
    public ResponseEntity<?> getByApplicationId(
            @PathVariable Long applicationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("meetingDate").descending());
        Page<JointMeeting> result = meetingRepository.findByApplicationId(applicationId, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/by-application/{applicationId}/all")
    public ResponseEntity<?> getAllByApplicationId(@PathVariable Long applicationId) {
        List<JointMeeting> meetings = meetingRepository.findByApplicationId(applicationId);
        return ResponseEntity.ok(meetings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<JointMeeting> meetingOpt = meetingRepository.findById(id);
        if (meetingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(meetingOpt.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody JointMeeting meeting) {
        Optional<JointMeeting> meetingOpt = meetingRepository.findById(id);
        if (meetingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        JointMeeting existing = meetingOpt.get();
        if (meeting.getMeetingDate() != null) {
            existing.setMeetingDate(meeting.getMeetingDate());
        }
        if (meeting.getMeetingLocation() != null) {
            existing.setMeetingLocation(meeting.getMeetingLocation());
        }
        if (meeting.getHostPerson() != null) {
            existing.setHostPerson(meeting.getHostPerson());
        }
        if (meeting.getAttendees() != null) {
            existing.setAttendees(meeting.getAttendees());
        }
        if (meeting.getDiscussionTopics() != null) {
            existing.setDiscussionTopics(meeting.getDiscussionTopics());
        }
        if (meeting.getOpinionsSummary() != null) {
            existing.setOpinionsSummary(meeting.getOpinionsSummary());
        }

        JointMeeting saved = meetingRepository.save(existing);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!meetingRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        meetingRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "删除成功"));
    }
}
