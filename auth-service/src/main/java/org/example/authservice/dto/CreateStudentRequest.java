package org.example.authservice.dto;

import lombok.Data;

@Data
public class CreateStudentRequest {
    private Long userId;
    private Long groupId;
}