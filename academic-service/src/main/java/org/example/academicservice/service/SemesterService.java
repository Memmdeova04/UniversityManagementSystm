package org.example.academicservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.CreateSemesterRequest;
import org.example.academicservice.dto.SemesterResponse;
import org.example.academicservice.entity.Semester;
import org.example.academicservice.exception.SemesterNotFoundException;
import org.example.academicservice.mapper.SemesterMapper;
import org.example.academicservice.repository.SemesterRepository;
import org.example.academicservice.util.SemesterStatus;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SemesterService {

    private final SemesterRepository semesterRepository;
    private final SemesterMapper semesterMapper;

    // ==================== YARAT ====================
    @Transactional
    public SemesterResponse createSemester(CreateSemesterRequest request) {
        Semester semester = new Semester();
        semester.setName(request.getName());
        semester.setStartDate(request.getStartDate());
        semester.setEndDate(request.getEndDate());
        semester.setStatus(SemesterStatus.ACTIVE);
        semester = semesterRepository.save(semester);
        return semesterMapper.toResponse(semester);
    }

    // ==================== GET ALL ====================
    public List<SemesterResponse> getAllSemesters() {
        return semesterRepository.findAllByOrderByStartDateDesc()
                .stream()
                .map(semesterMapper::toResponse)
                .collect(Collectors.toList());
    }

    // ==================== GET BY ID ====================
    public SemesterResponse getSemester(Long id) {
        Semester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new SemesterNotFoundException("Semestr tapılmadı, id: " + id));
        return semesterMapper.toResponse(semester);
    }

    // ==================== STATUS DƏYIŞ ====================
    @Transactional
    public SemesterResponse updateStatus(Long id, SemesterStatus status) {
        Semester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new SemesterNotFoundException("Semestr tapılmadı, id: " + id));
        semester.setStatus(status);
        semester = semesterRepository.save(semester);
        return semesterMapper.toResponse(semester);
    }

    // ==================== SİL ====================
    @Transactional
    public void deleteSemester(Long id) {
        if (!semesterRepository.existsById(id)) {
            throw new SemesterNotFoundException("Semestr tapılmadı, id: " + id);
        }
        semesterRepository.deleteById(id);
    }

    // ==================== AKTİV SEMESTER ====================
    public SemesterResponse getActiveSemester() {
        Semester semester = semesterRepository.findByStatus(SemesterStatus.ACTIVE)
                .orElseThrow(() -> new SemesterNotFoundException("Aktiv semestr tapılmadı."));
        return semesterMapper.toResponse(semester);
    }
}
