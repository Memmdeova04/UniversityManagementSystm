package org.example.academicservice.service;

import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.AssignTeacherRequest;
import org.example.academicservice.entity.Subject;
import org.example.academicservice.entity.TeacherSubject;
import org.example.academicservice.exception.SubjectNotFoundException;
import org.example.academicservice.exception.TeacherAlreadyAssignedException;
import org.example.academicservice.exception.TeacherNotFoundException;
import org.example.academicservice.repository.SubjectRepository;
import org.example.academicservice.repository.TeacherSubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherSubjectService {
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final SubjectRepository subjectRepository;

    // Əgər AuthServiceClient varsa, teacher-in mövcudluğunu yoxlamaq olar
    // private final AuthServiceClient authServiceClient;

    @Transactional
    public void assignTeacherToSubject(AssignTeacherRequest request) {
        // Teacher-in mövcudluğunu yoxlamaq üçün AuthService-ə sorğu göndərmək olar
        // Burada sadəcə teacherId-nin varlığını qəbul edirik

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new SubjectNotFoundException("Fənn tapılmadı, id: " + request.getSubjectId()));

        if (teacherSubjectRepository.existsByTeacherIdAndSubjectId(request.getTeacherId(), request.getSubjectId())) {
            throw new TeacherAlreadyAssignedException("Bu müəllim artıq bu fənnə təyin edilib");
        }

        TeacherSubject teacherSubject = new TeacherSubject();
        teacherSubject.setTeacherId(request.getTeacherId());
        teacherSubject.setSubject(subject);
        teacherSubjectRepository.save(teacherSubject);
    }

    public List<Long> getSubjectsByTeacherId(Long teacherId) {
        return teacherSubjectRepository.findByTeacherId(teacherId).stream()
                .map(ts -> ts.getSubject().getId())
                .collect(Collectors.toList());
    }

    @Transactional
    public void removeTeacherFromSubject(Long teacherId, Long subjectId) {
        TeacherSubject teacherSubject = teacherSubjectRepository
                .findByTeacherIdAndSubjectId(teacherId, subjectId)
                .orElseThrow(() -> new RuntimeException("Təyinat tapılmadı"));
        teacherSubjectRepository.delete(teacherSubject);
    }
}