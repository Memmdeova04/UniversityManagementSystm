package org.example.academicservice.mapper;

import org.example.academicservice.dto.GroupResponse;
import org.example.academicservice.entity.Group;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface GroupMapper {
    GroupResponse toResponse(Group group);
}
