package org.example.materialservice.client;



import org.example.materialservice.dto.StudentDto;
import org.example.materialservice.dto.StudentGroupDto;
import org.example.materialservice.dto.TeacherDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "auth-service", url = "${auth-service.url}")
public interface AuthServiceClient {

    @GetMapping("/api/auth/teachers/{id}")
    TeacherDto getTeacherById(@PathVariable Long id);
    @GetMapping("/api/auth/students/group/{groupId}")
    List<StudentDto> getStudentsByGroupId(@PathVariable Long groupId);
}
