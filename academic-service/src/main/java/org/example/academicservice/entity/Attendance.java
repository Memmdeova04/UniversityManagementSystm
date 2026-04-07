package org.example.academicservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "attendances")
@Getter
@Setter
public class Attendance extends BaseEntity {
    @Column(name = "student_id", nullable = false)
    private Long studentId; // auth service-dəki student ID

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private ClassSchedule schedule;

    private boolean present;
    private LocalDate date;
}
