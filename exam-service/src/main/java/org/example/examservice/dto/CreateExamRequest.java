package org.example.examservice.dto;


import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateExamRequest {
    private Long subjectId;
    private Long teacherId;
    private Long groupId;
    private LocalDateTime startTime;
}