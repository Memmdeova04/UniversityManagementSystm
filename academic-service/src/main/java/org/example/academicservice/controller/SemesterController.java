package org.example.academicservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.CreateSemesterRequest;
import org.example.academicservice.dto.SemesterResponse;
import org.example.academicservice.service.SemesterService;
import org.example.academicservice.util.SemesterStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic/semesters")
@RequiredArgsConstructor
public class SemesterController {

    private final SemesterService semesterService;

    @PostMapping
    public ResponseEntity<SemesterResponse> createSemester(
            @RequestBody CreateSemesterRequest request) {
        return ResponseEntity.ok(semesterService.createSemester(request));
    }

    @GetMapping
    public ResponseEntity<List<SemesterResponse>> getAllSemesters() {
        return ResponseEntity.ok(semesterService.getAllSemesters());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SemesterResponse> getSemester(@PathVariable Long id) {
        return ResponseEntity.ok(semesterService.getSemester(id));
    }

    @GetMapping("/active")
    public ResponseEntity<SemesterResponse> getActiveSemester() {
        return ResponseEntity.ok(semesterService.getActiveSemester());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<SemesterResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam SemesterStatus status) {
        return ResponseEntity.ok(semesterService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSemester(@PathVariable Long id) {
        semesterService.deleteSemester(id);
        return ResponseEntity.noContent().build();
    }
}