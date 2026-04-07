package org.example.academicservice.dto;

import lombok.Data;

@Data
public class StudentDto {
    private Long id;
    private String firstName;
    private String lastName;
    private Long groupId;
    private Double gpa;
}
