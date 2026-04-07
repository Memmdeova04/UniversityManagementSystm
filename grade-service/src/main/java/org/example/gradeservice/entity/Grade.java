package org.example.gradeservice.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.example.gradeservice.util.GradeStatus;

@Entity
@Table(name = "grades")
@Getter
@Setter
public class Grade extends BaseEntity {
    @Column(nullable = false)
    private Long studentId;  // auth service-dəki student ID

    @Column(nullable = false)
    private Long subjectId;   // academic service-dəki subject ID

    private Double activity;
    private Double independentWork;
    private Double presentation;
    private Double colloquium;
    private Double examScore;

    public Double getEntryScore() {
        return (activity != null ? activity : 0) +
                (independentWork != null ? independentWork : 0) +
                (presentation != null ? presentation : 0) +
                (colloquium != null ? colloquium : 0);
    }

    public Double getFinalScore() {
        return getEntryScore() + (examScore != null ? examScore : 0);
    }

    public GradeStatus getStatus() {
        if (getEntryScore() < 17) {
            return GradeStatus.NOT_ALLOWED_TO_EXAM;
        }
        if (examScore != null && examScore < 17) {
            return GradeStatus.FAILED_EXAM;
        }
        if (getFinalScore() < 51) {
            return GradeStatus.FAILED_TOTAL;
        }
        return GradeStatus.PASSED;
    }
    // Grade.java
    public String getLetterGrade() {
        Double final_ = getFinalScore();
        if (getStatus() != GradeStatus.PASSED) return "F";
        if (final_ >= 91) return "A";
        if (final_ >= 81) return "B";
        if (final_ >= 71) return "C";
        if (final_ >= 61) return "D";
        if (final_ >= 51) return "D";
        return "F";
    }
}