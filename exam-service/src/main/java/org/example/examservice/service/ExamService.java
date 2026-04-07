package org.example.examservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.examservice.client.AuthServiceClient;
import org.example.examservice.dto.*;
import org.example.examservice.entity.Exam;
import org.example.examservice.entity.ExamAnswer;
import org.example.examservice.entity.ExamQuestion;
import org.example.examservice.entity.ExamSession;
import org.example.examservice.repository.ExamAnswerRepository;
import org.example.examservice.repository.ExamQuestionRepository;
import org.example.examservice.repository.ExamRepository;
import org.example.examservice.repository.ExamSessionRepository;
import org.example.examservice.util.ExamStatus;
import org.example.examservice.util.SessionStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository questionRepository;
    private final ExamSessionRepository sessionRepository;
    private final ExamAnswerRepository answerRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final AuthServiceClient authServiceClient;

    @Transactional
    public ExamResponse createExam(CreateExamRequest request) {
        Exam exam = new Exam();
        exam.setSubjectId(request.getSubjectId());
        exam.setTeacherId(request.getTeacherId());
        exam.setGroupId(request.getGroupId());
        exam.setStartTime(request.getStartTime());
        exam.setDurationMinutes(120);
        exam.setStatus(ExamStatus.SCHEDULED);
        exam = examRepository.save(exam);
        log.info("İmtahan yaradıldı - examId: {}", exam.getId());
        return toResponse(exam);
    }

    @Transactional
    public void addQuestion(Long examId, CreateQuestionRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("İmtahan tapılmadı"));

        ExamQuestion question = new ExamQuestion();
        question.setExam(exam);
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectAnswer(request.getCorrectAnswer());
        questionRepository.save(question);
    }

    @Transactional
    public void addQuestions(Long examId, List<CreateQuestionRequest> requests) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("İmtahan tapılmadı"));

        for (CreateQuestionRequest request : requests) {
            ExamQuestion question = new ExamQuestion();
            question.setExam(exam);
            question.setQuestionText(request.getQuestionText());
            question.setOptionA(request.getOptionA());
            question.setOptionB(request.getOptionB());
            question.setOptionC(request.getOptionC());
            question.setOptionD(request.getOptionD());
            question.setCorrectAnswer(request.getCorrectAnswer());
            questionRepository.save(question);
        }
        log.info("{} sual əlavə edildi - examId: {}", requests.size(), examId);
    }

    @Transactional
    public void startExam(Long examId, Long studentId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("İmtahan tapılmadı"));

        sessionRepository.findByExamIdAndStudentId(examId, studentId)
                .ifPresent(s -> {
                    throw new RuntimeException("Bu imtahana artıq başlamısınız");
                });

        String code = String.format("%06d", new Random().nextInt(999999));

        ExamSession session = new ExamSession();
        session.setExam(exam);
        session.setStudentId(studentId);
        session.setVerificationCode(code);
        session.setStatus(SessionStatus.PENDING);
        sessionRepository.save(session);

        String email = authServiceClient.getStudentById(studentId).getEmail();

        Map<String, String> event = new HashMap<>();
        event.put("type", "EXAM_VERIFICATION_CODE");
        event.put("email", email);
        event.put("code", code);
        kafkaTemplate.send("email-notifications", event);

        log.info("İmtahan kodu göndərildi - studentId: {}, examId: {}", studentId, examId);
    }

    @Transactional
    public List<ExamQuestionDto> verifyCode(Long examId, Long studentId, String code) {
        ExamSession session = sessionRepository
                .findByExamIdAndStudentId(examId, studentId)
                .orElseThrow(() -> new RuntimeException("Sessiya tapılmadı"));

        if (!session.getVerificationCode().equals(code)) {
            throw new RuntimeException("Kod yanlışdır");
        }

        session.setCodeVerified(true);
        session.setStartedAt(LocalDateTime.now());
        session.setStatus(SessionStatus.IN_PROGRESS);
        sessionRepository.save(session);

        return questionRepository.findByExamId(examId)
                .stream()
                .map(q -> {
                    ExamQuestionDto dto = new ExamQuestionDto();
                    dto.setId(q.getId());
                    dto.setQuestionText(q.getQuestionText());
                    dto.setOptionA(q.getOptionA());
                    dto.setOptionB(q.getOptionB());
                    dto.setOptionC(q.getOptionC());
                    dto.setOptionD(q.getOptionD());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ExamResultResponse submitExam(Long examId, Long studentId,
                                         List<SubmitAnswerRequest> answers) {
        ExamSession session = sessionRepository
                .findByExamIdAndStudentId(examId, studentId)
                .orElseThrow(() -> new RuntimeException("Sessiya tapılmadı"));

        if (session.getStatus() == SessionStatus.FINISHED) {
            throw new RuntimeException("İmtahan artıq bitirilib");
        }

        LocalDateTime deadline = session.getStartedAt()
                .plusMinutes(session.getExam().getDurationMinutes());
        if (LocalDateTime.now().isAfter(deadline)) {
            throw new RuntimeException("İmtahan vaxtı bitib");
        }

        for (SubmitAnswerRequest ans : answers) {
            ExamAnswer answer = new ExamAnswer();
            answer.setSession(session);
            answer.setQuestionId(ans.getQuestionId());
            answer.setSelectedAnswer(ans.getSelectedAnswer());
            answerRepository.save(answer);
        }

        List<ExamQuestion> questions = questionRepository.findByExamId(examId);

        Map<Long, String> correctMap = questions.stream()
                .collect(Collectors.toMap(ExamQuestion::getId,
                        ExamQuestion::getCorrectAnswer));

        List<ExamAnswer> savedAnswers = answerRepository.findBySessionId(session.getId());
        int correctCount = (int) savedAnswers.stream()
                .filter(a -> correctMap.containsKey(a.getQuestionId()) &&
                        correctMap.get(a.getQuestionId()).equals(a.getSelectedAnswer()))
                .count();

        int totalQuestions = questions.size();
        double score = totalQuestions > 0
                ? Math.round((correctCount * 50.0 / totalQuestions) * 100.0) / 100.0
                : 0.0;

        session.setFinishedAt(LocalDateTime.now());
        session.setStatus(SessionStatus.FINISHED);
        session.setScore(score);
        sessionRepository.save(session);

        Map<String, Object> gradeEvent = new HashMap<>();
        gradeEvent.put("studentId", studentId);
        gradeEvent.put("subjectId", session.getExam().getSubjectId());
        gradeEvent.put("examScore", score);
        kafkaTemplate.send("exam-results", gradeEvent);

        log.info("İmtahan bitdi - studentId: {}, score: {}", studentId, score);

        ExamResultResponse result = new ExamResultResponse();
        result.setStudentId(studentId);
        result.setExamId(examId);
        result.setCorrectAnswers(correctCount);
        result.setTotalQuestions(totalQuestions);
        result.setScore(score);
        result.setFinishedAt(session.getFinishedAt());
        return result;
    }

    private ExamResponse toResponse(Exam exam) {
        ExamResponse r = new ExamResponse();
        r.setId(exam.getId());
        r.setSubjectId(exam.getSubjectId());
        r.setTeacherId(exam.getTeacherId());
        r.setGroupId(exam.getGroupId());
        r.setStartTime(exam.getStartTime());
        r.setStatus(exam.getStatus());
        return r;
    }
}
