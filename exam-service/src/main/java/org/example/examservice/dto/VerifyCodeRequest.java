package org.example.examservice.dto;

import lombok.Data;

@Data
public class VerifyCodeRequest {
    private Long studentId;
    private String code;
}