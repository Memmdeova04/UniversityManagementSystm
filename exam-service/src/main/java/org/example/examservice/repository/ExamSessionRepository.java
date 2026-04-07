package org.example.examservice.repository;

import org.example.examservice.entity.ExamSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {
    Optional<ExamSession> findByExamIdAndStudentId(Long examId, Long studentId);
}
