package org.example.academicservice.dto;

import lombok.Data;

@Data
public class CreateScheduleRequest {
    private Long subjectId;
    private Long teacherId;
    private Long groupId;
    private Long semesterId;
    private String day;
    private String time;
    private String room;
}