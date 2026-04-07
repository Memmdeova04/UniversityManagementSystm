package org.example.academicservice.repository;

import org.example.academicservice.entity.ClassSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {
    List<ClassSchedule> findByGroupId(Long groupId);
    List<ClassSchedule> findByTeacherId(Long teacherId);
}
