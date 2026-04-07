package org.example.gradeservice.repository;

import org.example.gradeservice.entity.Appeal;
import org.example.gradeservice.util.AppealStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppealRepository extends JpaRepository<Appeal, Long> {

    // Tələbənin bütün apellyasiyalarını tapmaq üçün
    List<Appeal> findByStudentId(Long studentId);

    // Statusa görə apellyasiyaları tapmaq üçün (OPEN/CLOSED)
    List<Appeal> findByStatus(AppealStatus status);

    // Müəyyən qiymətə (grade) aid apellyasiyaları tapmaq üçün
    List<Appeal> findByGradeId(Long gradeId);
}