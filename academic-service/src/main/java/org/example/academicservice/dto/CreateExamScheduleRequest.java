package org.example.academicservice.dto;


import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateExamScheduleRequest {
    private Long subjectId;
    private Long groupId;
    private LocalDate date;
    private LocalTime time;
    private String room;
}