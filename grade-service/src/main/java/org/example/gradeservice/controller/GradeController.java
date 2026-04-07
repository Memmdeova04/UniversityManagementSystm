package org.example.gradeservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.gradeservice.Service.GradingService;
import org.example.gradeservice.dto.CreateGradeRequest;
import org.example.gradeservice.dto.GradeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {
    private final GradingService gradingService;

    @PostMapping
    public ResponseEntity<GradeResponse> createGrade(@RequestBody CreateGradeRequest request) {
        return ResponseEntity.ok(gradingService.createGrade(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GradeResponse> getGrade(@PathVariable Long id) {
        return ResponseEntity.ok(gradingService.getGrade(id));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<GradeResponse>> getGradesByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(gradingService.getGradesByStudent(studentId));
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<GradeResponse>> getGradesBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(gradingService.getGradesBySubject(subjectId));
    }
}