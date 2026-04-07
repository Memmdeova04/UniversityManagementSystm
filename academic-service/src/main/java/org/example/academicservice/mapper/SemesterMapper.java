package org.example.academicservice.mapper;

import org.example.academicservice.dto.SemesterResponse;
import org.example.academicservice.entity.Semester;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SemesterMapper {
    SemesterResponse toResponse(Semester semester);
}