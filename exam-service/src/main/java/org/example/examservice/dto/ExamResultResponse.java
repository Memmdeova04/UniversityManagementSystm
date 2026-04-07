package org.example.examservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExamResultResponse {
    private Long studentId;
    private Long examId;
    private int correctAnswers;
    private int totalQuestions;
    private double score;
    private LocalDateTime finishedAt;
}