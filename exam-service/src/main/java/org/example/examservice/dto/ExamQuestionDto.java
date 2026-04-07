package org.example.examservice.dto;

import lombok.Data;

@Data
public class ExamQuestionDto {
    private Long id;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
}
