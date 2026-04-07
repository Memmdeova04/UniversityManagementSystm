package org.example.examservice.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateQuestionRequest {
     String questionText;
     String optionA;
     String optionB;
     String optionC;
     String optionD;
     String correctAnswer;
}
