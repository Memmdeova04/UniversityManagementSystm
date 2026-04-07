package org.example.academicservice.service;

import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.CreateSubjectRequest;
import org.example.academicservice.dto.SubjectResponse;
import org.example.academicservice.entity.Subject;
import org.example.academicservice.exception.SubjectAlreadyExistsException;
import org.example.academicservice.exception.SubjectNotFoundException;
import org.example.academicservice.mapper.SubjectMapper;
import org.example.academicservice.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubjectService {
    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;


    @Transactional
    public SubjectResponse createSubject(CreateSubjectRequest request) {
        if (subjectRepository.findByCode(request.getCode()).isPresent()) {
            throw new SubjectAlreadyExistsException("Bu kodla fənn artıq mövcuddur: " + request.getCode());
        }
        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setCode(request.getCode());
        subject.setCredits(request.getCredits());
        subject = subjectRepository.save(subject);
        return subjectMapper.toResponse(subject);
    }

    public List<SubjectResponse> getAllSubjects() {
        return subjectRepository.findAll().stream()
                .map(subjectMapper::toResponse)
                .collect(Collectors.toList());
    }

    public SubjectResponse getSubject(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException("Fənn tapılmadı, id: " + id));
        return subjectMapper.toResponse(subject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        if (!subjectRepository.existsById(id)) {
            throw new SubjectNotFoundException("Fənn tapılmadı, id: " + id);
        }
        subjectRepository.deleteById(id);
    }
}