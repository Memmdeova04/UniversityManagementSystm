package org.example.examservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.examservice.util.SessionStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam_sessions")
@Getter
@Setter
public class ExamSession extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @Column(nullable = false)
    private Long studentId;

    private String verificationCode;
    private boolean codeVerified = false;

    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    @Enumerated(EnumType.STRING)
    private SessionStatus status = SessionStatus.PENDING;
    // PENDING, IN_PROGRESS, FINISHED

    private Double score;  // 50 üzərindən
}