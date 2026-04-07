package org.example.academicservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "teacher_subjects")
@Getter
@Setter
public class TeacherSubject extends BaseEntity {
    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;  // auth service-dəki teacher ID

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
}