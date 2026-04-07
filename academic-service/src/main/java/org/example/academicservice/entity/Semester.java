package org.example.academicservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.academicservice.util.SemesterStatus;

import java.time.LocalDate;

@Entity
@Table(name = "semesters")
@Getter
@Setter
public class Semester extends BaseEntity {

    @Column(nullable = false)
    private String name; // məs: "2024-2025 Payız"

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SemesterStatus status = SemesterStatus.ACTIVE;
}
