package org.example.examservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

// ExamAnswer.java
@Entity
@Table(name = "exam_answers")
@Getter
@Setter
public class ExamAnswer extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private ExamSession session;

    @Column(nullable = false)
    private Long questionId;

    private String selectedAnswer;  // "A", "B", "C", "D"
}
