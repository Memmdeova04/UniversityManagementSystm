package org.example.examservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.examservice.util.ExamStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "exams")
@Getter
@Setter
public class Exam extends BaseEntity {
    @Column(nullable = false)
    private Long subjectId;

    @Column(nullable = false)
    private Long teacherId;

    private Long groupId;

    @Column(nullable = false)
    private LocalDateTime startTime;

    private Integer durationMinutes = 120;

    @Enumerated(EnumType.STRING)
    private ExamStatus status = ExamStatus.SCHEDULED;
}