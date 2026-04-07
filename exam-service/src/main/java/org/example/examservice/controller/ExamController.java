package org.example.examservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.examservice.dto.*;
import org.example.examservice.service.ExamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @PostMapping
    public ResponseEntity<ExamResponse> createExam(@RequestBody CreateExamRequest request) {
        return ResponseEntity.ok(examService.createExam(request));
    }

    @PostMapping("/{examId}/questions")
    public ResponseEntity<Void> addQuestion(@PathVariable Long examId,
                                            @RequestBody CreateQuestionRequest request) {
        examService.addQuestion(examId, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{examId}/questions/batch")
    public ResponseEntity<Void> addQuestions(@PathVariable Long examId,
                                             @RequestBody CreateQuestionsRequest request) {
        examService.addQuestions(examId, request.getQuestions());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{examId}/start")
    public ResponseEntity<Void> startExam(@PathVariable Long examId,
                                          @RequestBody StartExamRequest request) {
        examService.startExam(examId, request.getStudentId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{examId}/verify")
    public ResponseEntity<List<ExamQuestionDto>> verifyCode(@PathVariable Long examId,
                                                            @RequestBody VerifyCodeRequest request) {
        return ResponseEntity.ok(
                examService.verifyCode(examId, request.getStudentId(), request.getCode()));
    }

    @PostMapping("/{examId}/submit")
    public ResponseEntity<ExamResultResponse> submitExam(
            @PathVariable Long examId,
            @RequestParam Long studentId,
            @RequestBody List<SubmitAnswerRequest> answers) {
        return ResponseEntity.ok(examService.submitExam(examId, studentId, answers));
    }
}