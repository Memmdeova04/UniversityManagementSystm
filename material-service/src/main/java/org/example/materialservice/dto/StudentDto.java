package org.example.materialservice.dto;

import lombok.Data;

@Data
public class StudentDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email; // ← ƏLAVƏ ET
}
