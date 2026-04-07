package org.example.academicservice.service;


import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.CreateScheduleRequest;
import org.example.academicservice.entity.ClassSchedule;
import org.example.academicservice.entity.Group;
import org.example.academicservice.entity.Semester;
import org.example.academicservice.entity.Subject;
import org.example.academicservice.exception.GroupNotFoundException;
import org.example.academicservice.exception.ScheduleNotFoundException;
import org.example.academicservice.exception.SemesterNotFoundException;
import org.example.academicservice.exception.SubjectNotFoundException;
import org.example.academicservice.repository.ClassScheduleRepository;
import org.example.academicservice.repository.GroupRepository;
import org.example.academicservice.repository.SemesterRepository;
import org.example.academicservice.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassScheduleService {
    private final ClassScheduleRepository scheduleRepository;
    private final SubjectRepository subjectRepository;
    private final GroupRepository groupRepository;
    private final SemesterRepository semesterRepository;

    @Transactional
    public ClassSchedule createSchedule(CreateScheduleRequest request) {
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new SubjectNotFoundException("Fənn tapılmadı"));
        Group group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new GroupNotFoundException("Qrup tapılmadı"));
        Semester semester = semesterRepository.findById(request.getSemesterId())
                .orElseThrow(() -> new SemesterNotFoundException("Semestr tapılmadı"));

        ClassSchedule schedule = new ClassSchedule();
        schedule.setSubject(subject);
        schedule.setTeacherId(request.getTeacherId());
        schedule.setGroup(group);
        schedule.setSemester(semester);
        schedule.setDay(request.getDay());
        schedule.setTime(request.getTime());
        schedule.setRoom(request.getRoom());
        return scheduleRepository.save(schedule);
    }

    public ClassSchedule getSchedule(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ScheduleNotFoundException("Cədvəl tapılmadı"));
    }

    public List<ClassSchedule> getSchedulesByGroup(Long groupId) {
        return scheduleRepository.findByGroupId(groupId);
    }

    public List<ClassSchedule> getSchedulesByTeacher(Long teacherId) {
        return scheduleRepository.findByTeacherId(teacherId);
    }

    @Transactional
    public void deleteSchedule(Long id) {
        if (!scheduleRepository.existsById(id)) {
            throw new ScheduleNotFoundException("Cədvəl tapılmadı");
        }
        scheduleRepository.deleteById(id);
    }
}