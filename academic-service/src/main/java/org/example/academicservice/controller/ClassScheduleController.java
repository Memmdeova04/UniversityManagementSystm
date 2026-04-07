package org.example.academicservice.controller;



import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.CreateScheduleRequest;
import org.example.academicservice.entity.ClassSchedule;
import org.example.academicservice.service.ClassScheduleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academic/schedules")
@RequiredArgsConstructor
public class ClassScheduleController {
    private final ClassScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<ClassSchedule> createSchedule(@RequestBody CreateScheduleRequest request) {
        return ResponseEntity.ok(scheduleService.createSchedule(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassSchedule> getSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.getSchedule(id));
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<ClassSchedule>> getSchedulesByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(scheduleService.getSchedulesByGroup(groupId));
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<ClassSchedule>> getSchedulesByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(scheduleService.getSchedulesByTeacher(teacherId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }
}
