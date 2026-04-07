package org.example.academicservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.AssignTeacherRequest;
import org.example.academicservice.service.TeacherSubjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic/teacher-subjects")
@RequiredArgsConstructor
public class TeacherSubjectController {
    private final TeacherSubjectService teacherSubjectService;

    @PostMapping
    public ResponseEntity<Void> assignTeacher(@RequestBody AssignTeacherRequest request) {
        teacherSubjectService.assignTeacherToSubject(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/teachers/{teacherId}/subjects")
    public ResponseEntity<List<Long>> getSubjectsByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(teacherSubjectService.getSubjectsByTeacherId(teacherId));
    }

    @DeleteMapping("/teachers/{teacherId}/subjects/{subjectId}")
    public ResponseEntity<Void> removeTeacherFromSubject(@PathVariable Long teacherId, @PathVariable Long subjectId) {
        teacherSubjectService.removeTeacherFromSubject(teacherId, subjectId);
        return ResponseEntity.noContent().build();
    }
}
