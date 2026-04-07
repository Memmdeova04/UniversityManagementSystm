package org.example.academicservice.service;



import lombok.RequiredArgsConstructor;
import org.example.academicservice.dto.AttendanceStatsDto;
import org.example.academicservice.dto.CreateAttendanceRequest;
import org.example.academicservice.entity.Attendance;
import org.example.academicservice.entity.ClassSchedule;
import org.example.academicservice.exception.AttendanceNotFoundException;
import org.example.academicservice.exception.ScheduleNotFoundException;
import org.example.academicservice.repository.AttendanceRepository;
import org.example.academicservice.repository.ClassScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final ClassScheduleRepository scheduleRepository;

    @Transactional
    public Attendance markAttendance(CreateAttendanceRequest request) {
        ClassSchedule schedule = scheduleRepository.findById(request.getScheduleId())
                .orElseThrow(() -> new ScheduleNotFoundException("Cədvəl tapılmadı"));

        Attendance attendance = new Attendance();
        attendance.setSchedule(schedule);
        attendance.setStudentId(request.getStudentId());
        attendance.setPresent(request.isPresent());
        attendance.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());
        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getAttendanceByStudentAndDateRange(Long studentId, LocalDate start, LocalDate end) {
        return attendanceRepository.findByStudentIdAndDateBetween(studentId, start, end);
    }

    public List<Attendance> getAttendanceBySchedule(Long scheduleId) {
        return attendanceRepository.findByScheduleId(scheduleId);
    }

    public Attendance getAttendance(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new AttendanceNotFoundException("Davamiyyət qeydi tapılmadı"));
    }

    @Transactional
    public void updateAttendance(Long id, boolean present) {
        Attendance attendance = getAttendance(id);
        attendance.setPresent(present);
        attendanceRepository.save(attendance);
    }
    public AttendanceStatsDto getStudentStats(Long studentId, Long subjectId) {
        List<Attendance> attendances = attendanceRepository
                .findByStudentIdAndScheduleSubjectId(studentId, subjectId);

        int totalLessons = attendances.size();
        int attendedLessons = (int) attendances.stream()
                .filter(Attendance::isPresent)
                .count();
        int missedLessons = totalLessons - attendedLessons;
        double percentage = totalLessons > 0
                ? (attendedLessons * 100.0) / totalLessons
                : 0.0;

        AttendanceStatsDto stats = new AttendanceStatsDto();
        stats.setStudentId(studentId);
        stats.setSubjectId(subjectId);
        stats.setTotalLessons(totalLessons);
        stats.setAttendedLessons(attendedLessons);
        stats.setMissedLessons(missedLessons);
        stats.setAttendancePercentage(Math.round(percentage * 100.0) / 100.0);
        return stats;
    }

    // Tələbənin bütün fənlər üzrə statistikası
    public List<AttendanceStatsDto> getAllStatsForStudent(Long studentId) {
        List<Attendance> allAttendances = attendanceRepository
                .findByStudentId(studentId);

        // SubjectId-yə görə qruplaşdır
        Map<Long, List<Attendance>> bySubject = allAttendances.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getSchedule().getSubject().getId()
                ));

        return bySubject.entrySet().stream()
                .map(entry -> {
                    Long subjectId = entry.getKey();
                    List<Attendance> list = entry.getValue();
                    int total = list.size();
                    int attended = (int) list.stream()
                            .filter(Attendance::isPresent).count();
                    int missed = total - attended;
                    double pct = total > 0 ? (attended * 100.0) / total : 0.0;

                    AttendanceStatsDto dto = new AttendanceStatsDto();
                    dto.setStudentId(studentId);
                    dto.setSubjectId(subjectId);
                    dto.setTotalLessons(total);
                    dto.setAttendedLessons(attended);
                    dto.setMissedLessons(missed);
                    dto.setAttendancePercentage(Math.round(pct * 100.0) / 100.0);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}