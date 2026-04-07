package org.example.academicservice.repository;

import org.example.academicservice.entity.Semester;
import org.example.academicservice.util.SemesterStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
    Optional<Semester> findByStatus(SemesterStatus status);
    List<Semester> findAllByOrderByStartDateDesc();
}