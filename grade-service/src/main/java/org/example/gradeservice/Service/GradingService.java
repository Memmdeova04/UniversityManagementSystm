package org.example.gradeservice.Service;

import lombok.RequiredArgsConstructor;
import org.example.gradeservice.client.AcademicServiceClient;
import org.example.gradeservice.client.AuthServiceClient;
import org.example.gradeservice.dto.CreateGradeRequest;
import org.example.gradeservice.dto.GradeResponse;
import org.example.gradeservice.dto.SubjectDto;
import org.example.gradeservice.dto.StudentDto;
import org.example.gradeservice.entity.Grade;
import org.example.gradeservice.exception.GradeNotFoundException;
import org.example.gradeservice.mapper.GradeMapper;
import org.example.gradeservice.repository.GradeRepository;
import org.example.gradeservice.util.GradeStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GradingService {
    private final GradeRepository gradeRepository;
    private final GradeMapper gradeMapper;
    private final AuthServiceClient authClient;
    private final AcademicServiceClient academicClient;

    @Transactional
    public GradeResponse createGrade(CreateGradeRequest request) {
        // Əgər artıq bu fənndən qiyməti varsa, üzərinə yaz (25% hüququ)
        Grade grade = gradeRepository
                .findByStudentIdAndSubjectId(request.getStudentId(), request.getSubjectId())
                .orElse(new Grade());

        grade.setStudentId(request.getStudentId());
        grade.setSubjectId(request.getSubjectId());
        grade.setActivity(request.getActivity());
        grade.setIndependentWork(request.getIndependentWork());
        grade.setPresentation(request.getPresentation());
        grade.setColloquium(request.getColloquium());
        grade.setExamScore(request.getExamScore());
        grade = gradeRepository.save(grade);

        recalculateAndUpdateGpa(request.getStudentId());
        return enrichGradeResponse(grade);
    }

    public GradeResponse getGrade(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new GradeNotFoundException("Qiymət tapılmadı, id: " + id));
        return enrichGradeResponse(grade);
    }

    public List<GradeResponse> getGradesByStudent(Long studentId) {
        List<Grade> grades = gradeRepository.findAllByStudentId(studentId);
        return grades.stream()
                .map(this::enrichGradeResponse)
                .collect(Collectors.toList());
    }

    public List<GradeResponse> getGradesBySubject(Long subjectId) {
        List<Grade> grades = gradeRepository.findAllBySubjectId(subjectId);
        return grades.stream()
                .map(this::enrichGradeResponse)
                .collect(Collectors.toList());
    }

    // ==================== GPA HESABLAMA ====================
    private void recalculateAndUpdateGpa(Long studentId) {
        List<Grade> allGrades = gradeRepository.findAllByStudentId(studentId);

        double totalWeightedScore = 0.0;
        int totalCredits = 0;

        for (Grade g : allGrades) {
            SubjectDto subject = academicClient.getSubjectById(g.getSubjectId());
            int credits = subject.getCredits();

            // PASSED isə real bal, deyilsə 0 — amma credits sayılır
            double gpaPoint = (g.getStatus() == GradeStatus.PASSED)
                    ? convertToGpaPoint(g.getFinalScore())
                    : 0.0;

            totalWeightedScore += gpaPoint * credits;
            totalCredits += credits;
        }

        double gpa = totalCredits > 0 ? totalWeightedScore / totalCredits : 0.0;
        gpa = Math.round(gpa * 100.0) / 100.0;

        authClient.updateStudentGpa(studentId, gpa);
    }

    private double convertToGpaPoint(Double finalScore) {
        if (finalScore == null) return 0.0;
        if (finalScore >= 91) return 4.0;
        if (finalScore >= 81) return 3.0;
        if (finalScore >= 71) return 2.0;
        if (finalScore >= 61) return 1.0;
        if (finalScore >= 51) return 1.0;
        return 0.0;
    }

    // ==================== ENRICH RESPONSE ====================
    private GradeResponse enrichGradeResponse(Grade grade) {
        GradeResponse response = gradeMapper.toResponse(grade);

        StudentDto student = authClient.getStudentById(grade.getStudentId());
        response.setStudentName(student.getFirstName() + " " + student.getLastName());

        SubjectDto subject = academicClient.getSubjectById(grade.getSubjectId());
        response.setSubjectName(subject.getName());

        response.setEntryScore(grade.getEntryScore());
        response.setExamScore(grade.getExamScore());
        response.setFinalScore(grade.getFinalScore());
        response.setStatus(grade.getStatus());
        response.setLetterGrade(grade.getLetterGrade()); // ← BURA ƏLAVƏ ET

        return response;
    }
}