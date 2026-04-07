package org.example.academicservice.dto;

import lombok.Data;
import org.example.academicservice.util.SemesterStatus;

import java.time.LocalDate;

@Data
public class SemesterResponse {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private SemesterStatus status;
}