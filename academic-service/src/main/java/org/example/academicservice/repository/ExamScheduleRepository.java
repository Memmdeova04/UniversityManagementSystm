package org.example.academicservice.repository;


import org.example.academicservice.entity.ExamSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
    List<ExamSchedule> findByGroupId(Long groupId);
    List<ExamSchedule> findBySubjectId(Long subjectId);
}