package org.example.academicservice.dto;

import lombok.Data;

@Data
public class AssignTeacherRequest {
    private Long teacherId;
    private Long subjectId;
}
