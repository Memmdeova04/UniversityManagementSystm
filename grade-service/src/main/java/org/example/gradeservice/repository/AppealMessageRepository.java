package org.example.gradeservice.repository;

import org.example.gradeservice.entity.AppealMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AppealMessageRepository extends JpaRepository<AppealMessage, Long> {

    // Müəyyən apellyasiyaya aid bütün mesajları tapmaq üçün (sıralama əlavə edilə bilər)
    List<AppealMessage> findByAppealIdOrderByCreatedAtAsc(Long appealId);

    // Müəyyən istifadəçinin (tələbə/müəllim) göndərdiyi mesajları tapmaq üçün
    List<AppealMessage> findBySenderId(Long senderId);
}