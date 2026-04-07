package org.example.authservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.authservice.dto.*;
import org.example.authservice.service.AuthService;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("userId");
        authService.changePassword(request, currentUserId);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok().build();
    }

    // Admin endpoints
    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(authService.createUser(request));
    }

    @PostMapping("/students")
    public ResponseEntity<StudentResponse> createStudent(@RequestBody CreateStudentRequest request) {
        return ResponseEntity.ok(authService.createStudent(request));
    }

    @PostMapping("/teachers")
    public ResponseEntity<TeacherResponse> createTeacher(@RequestBody CreateTeacherRequest request) {
        return ResponseEntity.ok(authService.createTeacher(request));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(authService.getUser(id));
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<StudentResponse> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(authService.getStudent(id));
    }

    @GetMapping("/teachers/{id}")
    public ResponseEntity<TeacherResponse> getTeacher(@PathVariable Long id) {
        return ResponseEntity.ok(authService.getTeacher(id));
    }

    @PutMapping("/users/{id}/toggle-active")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        authService.toggleActive(id);
        return ResponseEntity.ok().build();
    }
    @PutMapping("/students/{id}/gpa")
    public ResponseEntity<Void> updateStudentGpa(
            @PathVariable Long id,
            @RequestParam Double gpa) {
        authService.updateStudentGpa(id, gpa);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/students/group/{groupId}")
    public ResponseEntity<List<StudentResponse>> getStudentsByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(authService.getStudentsByGroupId(groupId));
    }
}
