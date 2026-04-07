package org.example.examservice.dto;

import lombok.Data;
import org.example.examservice.util.ExamStatus;
import java.time.LocalDateTime;

@Data
public class ExamResponse {
    private Long id;
    private Long subjectId;
    private Long teacherId;
    private Long groupId;
    private LocalDateTime startTime;
    private ExamStatus status;
}