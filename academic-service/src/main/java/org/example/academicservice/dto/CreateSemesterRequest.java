package org.example.academicservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateSemesterRequest {
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
}