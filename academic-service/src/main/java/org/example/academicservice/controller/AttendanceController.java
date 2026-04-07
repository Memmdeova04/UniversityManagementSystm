package org.example.academicservice.controller;



import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.AttendanceStatsDto;
import org.example.academicservice.dto.CreateAttendanceRequest;
import org.example.academicservice.entity.Attendance;
import org.example.academicservice.service.AttendanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/academic/attendances")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<Attendance> markAttendance(@RequestBody CreateAttendanceRequest request) {
        return ResponseEntity.ok(attendanceService.markAttendance(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendance(@PathVariable Long id) {
        return ResponseEntity.ok(attendanceService.getAttendance(id));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attendance>> getAttendanceByStudent(
            @PathVariable Long studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(attendanceService.getAttendanceByStudentAndDateRange(studentId, start, end));
    }

    @GetMapping("/schedule/{scheduleId}")
    public ResponseEntity<List<Attendance>> getAttendanceBySchedule(@PathVariable Long scheduleId) {
        return ResponseEntity.ok(attendanceService.getAttendanceBySchedule(scheduleId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateAttendance(@PathVariable Long id, @RequestParam boolean present) {
        attendanceService.updateAttendance(id, present);
        return ResponseEntity.ok().build();
    }
    // Tələbənin bir fənn üzrə statistikası
    @GetMapping("/student/{studentId}/stats/{subjectId}")
    public ResponseEntity<AttendanceStatsDto> getStudentStats(
            @PathVariable Long studentId,
            @PathVariable Long subjectId) {
        return ResponseEntity.ok(attendanceService.getStudentStats(studentId, subjectId));
    }

    // Tələbənin bütün fənlər üzrə statistikası
    @GetMapping("/student/{studentId}/stats")
    public ResponseEntity<List<AttendanceStatsDto>> getAllStatsForStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(attendanceService.getAllStatsForStudent(studentId));
    }
}
