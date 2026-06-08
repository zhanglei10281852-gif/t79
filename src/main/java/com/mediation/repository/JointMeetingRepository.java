package com.mediation.repository;

import com.mediation.entity.JointMeeting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JointMeetingRepository extends JpaRepository<JointMeeting, Long> {

    List<JointMeeting> findByApplicationId(Long applicationId);

    Page<JointMeeting> findByApplicationId(Long applicationId, Pageable pageable);
}
