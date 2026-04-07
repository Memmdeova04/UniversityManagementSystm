package org.example.academicservice.mapper;


import org.example.academicservice.dto.ExamScheduleResponse;
import org.example.academicservice.entity.ExamSchedule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ExamScheduleMapper {

    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "subjectName", source = "subject.name")
    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "groupName", source = "group.name")
    ExamScheduleResponse toResponse(ExamSchedule examSchedule);
}
