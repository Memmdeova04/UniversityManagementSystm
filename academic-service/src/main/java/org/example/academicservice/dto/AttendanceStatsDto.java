package org.example.academicservice.dto;

import lombok.Data;

@Data
public class AttendanceStatsDto {
    private Long studentId;
    private Long subjectId;
    private String subjectName;
    private int totalLessons;
    private int attendedLessons;
    private int missedLessons;
    private double attendancePercentage;
}