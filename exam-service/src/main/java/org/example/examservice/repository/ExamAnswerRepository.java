package org.example.examservice.repository;


import org.example.examservice.entity.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {
    List<ExamAnswer> findBySessionId(Long sessionId);
}
