package org.example.gradeservice.dto;


import lombok.Data;
import org.example.gradeservice.util.GradeStatus;

@Data
public class GradeResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String subjectName;
    private Double entryScore;
    private Double examScore;
    private Double finalScore;
    private GradeStatus status;
    private String letterGrade;
}