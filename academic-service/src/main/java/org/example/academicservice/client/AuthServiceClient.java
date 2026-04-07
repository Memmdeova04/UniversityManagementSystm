package org.example.academicservice.client;

import org.example.academicservice.dto.StudentDto;
import org.example.academicservice.dto.TeacherDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auth-service", url = "${auth-service.url}")
public interface AuthServiceClient {
    @GetMapping("/api/auth/students/{id}")
    StudentDto getStudentById(@PathVariable Long id);

    @GetMapping("/api/auth/teachers/{id}")
    TeacherDto getTeacherById(@PathVariable Long id);
}