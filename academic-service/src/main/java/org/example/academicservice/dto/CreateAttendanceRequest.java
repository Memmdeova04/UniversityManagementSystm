package org.example.academicservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateAttendanceRequest {
    private Long scheduleId;
    private Long studentId;
    private boolean present;
    private LocalDate date;
}
