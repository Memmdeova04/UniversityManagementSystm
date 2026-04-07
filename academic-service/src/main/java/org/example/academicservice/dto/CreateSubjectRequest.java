package org.example.academicservice.dto;

import lombok.Data;

@Data
public class CreateSubjectRequest {
    private String name;
    private String code;
    private Integer credits;
}
