package org.example.academicservice.dto;


import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ExamScheduleResponse {
    private Long id;
    private Long subjectId;
    private String subjectName;
    private Long groupId;
    private String groupName;
    private LocalDate date;
    private LocalTime time;
    private String room;
}