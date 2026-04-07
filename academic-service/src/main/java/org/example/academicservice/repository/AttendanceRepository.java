package org.example.academicservice.repository;


import org.example.academicservice.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentIdAndDateBetween(Long studentId, LocalDate start, LocalDate end);
    List<Attendance> findByScheduleId(Long scheduleId);
    List<Attendance> findByStudentId(Long studentId);
    @Query("SELECT a FROM Attendance a WHERE a.studentId = :studentId " +
            "AND a.schedule.subject.id = :subjectId")
    List<Attendance> findByStudentIdAndScheduleSubjectId(
            @Param("studentId") Long studentId,
            @Param("subjectId") Long subjectId);
}
