package org.example.examservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class CreateQuestionsRequest {
    private List<CreateQuestionRequest> questions;
}