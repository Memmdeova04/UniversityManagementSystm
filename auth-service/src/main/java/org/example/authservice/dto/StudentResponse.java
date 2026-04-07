package org.example.authservice.dto;

import lombok.Data;

@Data
public class StudentResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private Long groupId;
    private Double gpa;
    private String email;
    private Long userId;
}
