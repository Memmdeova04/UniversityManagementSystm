package org.example.materialservice.dto;


import lombok.Data;
import org.example.materialservice.util.MaterialType;
import java.time.LocalDateTime;

@Data
public class MaterialResponse {
    private Long id;
    private Long subjectId;
    private String subjectName;
    private Long teacherId;
    private String teacherName;
    private String fileName;
    private String fileUrl;
    private MaterialType type;
    private String description;
    private LocalDateTime createdAt;
}