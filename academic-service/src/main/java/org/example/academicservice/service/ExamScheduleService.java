package org.example.academicservice.service;


import lombok.RequiredArgsConstructor;

import org.example.academicservice.dto.CreateExamScheduleRequest;
import org.example.academicservice.dto.ExamScheduleResponse;
import org.example.academicservice.entity.ExamSchedule;
import org.example.academicservice.entity.Group;
import org.example.academicservice.entity.Subject;

import org.example.academicservice.exception.ExamScheduleNotFoundException;
import org.example.academicservice.exception.GroupNotFoundException;
import org.example.academicservice.exception.SubjectNotFoundException;

import org.example.academicservice.mapper.ExamScheduleMapper;
import org.example.academicservice.repository.ExamScheduleRepository;
import org.example.academicservice.repository.GroupRepository;
import org.example.academicservice.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamScheduleService {

    private final ExamScheduleRepository examScheduleRepository;
    private final SubjectRepository subjectRepository;
    private final GroupRepository groupRepository;
    private final ExamScheduleMapper examScheduleMapper;

    // ==================== YARAT ====================
    @Transactional
    public ExamScheduleResponse createExamSchedule(CreateExamScheduleRequest request) {
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new SubjectNotFoundException("Fənn tapılmadı, id: " + request.getSubjectId()));

        Group group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new GroupNotFoundException("Qrup tapılmadı, id: " + request.getGroupId()));

        ExamSchedule examSchedule = new ExamSchedule();
        examSchedule.setSubject(subject);
        examSchedule.setGroup(group);
        examSchedule.setDate(request.getDate());
        examSchedule.setTime(request.getTime());
        examSchedule.setRoom(request.getRoom());

        examSchedule = examScheduleRepository.save(examSchedule);
        return examScheduleMapper.toResponse(examSchedule);
    }

    // ==================== GET BY ID ====================
    public ExamScheduleResponse getExamSchedule(Long id) {
        ExamSchedule examSchedule = examScheduleRepository.findById(id)
                .orElseThrow(() -> new ExamScheduleNotFoundException("İmtahan cədvəli tapılmadı, id: " + id));
        return examScheduleMapper.toResponse(examSchedule);
    }

    // ==================== GET BY GROUP ====================
    public List<ExamScheduleResponse> getExamSchedulesByGroup(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new GroupNotFoundException("Qrup tapılmadı, id: " + groupId);
        }
        return examScheduleRepository.findByGroupId(groupId)
                .stream()
                .map(examScheduleMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ==================== GET BY SUBJECT ====================
    public List<ExamScheduleResponse> getExamSchedulesBySubject(Long subjectId) {
        if (!subjectRepository.existsById(subjectId)) {
            throw new SubjectNotFoundException("Fənn tapılmadı, id: " + subjectId);
        }
        return examScheduleRepository.findBySubjectId(subjectId)
                .stream()
                .map(examScheduleMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ==================== GET ALL ====================
    public List<ExamScheduleResponse> getAllExamSchedules() {
        return examScheduleRepository.findAll()
                .stream()
                .map(examScheduleMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ==================== DELETE ====================
    @Transactional
    public void deleteExamSchedule(Long id) {
        if (!examScheduleRepository.existsById(id)) {
            throw new ExamScheduleNotFoundException("İmtahan cədvəli tapılmadı, id: " + id);
        }
        examScheduleRepository.deleteById(id);
    }
}