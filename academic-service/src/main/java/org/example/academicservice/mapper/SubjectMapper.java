package org.example.academicservice.mapper;

import org.example.academicservice.dto.SubjectResponse;
import org.example.academicservice.entity.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SubjectMapper {
    SubjectResponse toResponse(Subject subject);
}