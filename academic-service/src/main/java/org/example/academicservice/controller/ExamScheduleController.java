package org.example.academicservice.controller;


import lombok.RequiredArgsConstructor;

import org.example.academicservice.dto.CreateExamScheduleRequest;
import org.example.academicservice.dto.ExamScheduleResponse;
import org.example.academicservice.service.ExamScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic/exam-schedules")
@RequiredArgsConstructor
public class ExamScheduleController {

    private final ExamScheduleService examScheduleService;

    @PostMapping
    public ResponseEntity<ExamScheduleResponse> createExamSchedule(
            @RequestBody CreateExamScheduleRequest request) {
        return ResponseEntity.ok(examScheduleService.createExamSchedule(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExamScheduleResponse> getExamSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(examScheduleService.getExamSchedule(id));
    }

    @GetMapping
    public ResponseEntity<List<ExamScheduleResponse>> getAllExamSchedules() {
        return ResponseEntity.ok(examScheduleService.getAllExamSchedules());
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<ExamScheduleResponse>> getByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(examScheduleService.getExamSchedulesByGroup(groupId));
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<ExamScheduleResponse>> getBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(examScheduleService.getExamSchedulesBySubject(subjectId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExamSchedule(@PathVariable Long id) {
        examScheduleService.deleteExamSchedule(id);
        return ResponseEntity.noContent().build();
    }
}