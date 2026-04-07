package org.example.notificationservice.service;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notificationservice.dto.NotificationEvent;
import org.example.notificationservice.entity.NotificationLog;

import org.example.notificationservice.repository.NotificationLogRepository;
import org.example.notificationservice.util.NotificationStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final EmailService emailService;
    private final NotificationLogRepository logRepository;

    public void processEvent(NotificationEvent event) {
        String subject = buildSubject(event.getType(), event.getData());
        String body = buildBody(event.getType(), event.getData());

        NotificationLog notifLog = new NotificationLog();
        notifLog.setRecipientEmail(event.getEmail());
        notifLog.setType(event.getType());
        notifLog.setSubject(subject);
        notifLog.setBody(body);

        try {
            emailService.sendEmail(event.getEmail(), subject, body);
            notifLog.setStatus(NotificationStatus.SENT);
            log.info("Bildiriş göndərildi - tip: {}, email: {}", event.getType(), event.getEmail());
        } catch (Exception e) {
            notifLog.setStatus(NotificationStatus.FAILED);
            notifLog.setErrorMessage(e.getMessage());
            log.error("Bildiriş göndərilə bilmədi - tip: {}, email: {}, səbəb: {}",
                    event.getType(), event.getEmail(), e.getMessage());
        }

        logRepository.save(notifLog);
    }

    private String buildSubject(String type, Map<String, String> data) {
        return switch (type) {
            case "WELCOME_NEW_USER"  -> "Xoş gəldiniz - Hesabınız yaradıldı";
            case "PASSWORD_RESET"   -> "Şifrə Bərpası";
            case "APPEAL_REPLY"     -> "Apellyasiyanıza cavab gəldi";
            case "NEW_MATERIAL"     -> "Yeni tədris materialı əlavə edildi";
            default                 -> "Bildiriş";
        };
    }

    private String buildBody(String type, Map<String, String> data) {
        return switch (type) {
            case "WELCOME_NEW_USER" -> """
                    Hörmətli istifadəçi,
                    
                    Hesabınız uğurla yaradıldı.
                    İlk girişdə aşağıdakı şifrəni istifadə edin:
                    
                    Şifrə: %s
                    
                    Diqqət: İlk girişdə şifrənizi dəyişdirməlisiniz.
                    
                    Hörmətlə,
                    University Management System
                    """.formatted(data.getOrDefault("password", ""));

            case "PASSWORD_RESET" -> """
                    Hörmətli istifadəçi,
                    
                    Şifrə bərpası sorğusu alındı.
                    Aşağıdakı token vasitəsilə şifrənizi sıfırlaya bilərsiniz:
                    
                    Token: %s
                    
                    Bu token 1 saat ərzində etibarlıdır.
                    Əgər bu sorğu sizin tərəfinizdən edilməyibsə, bu emaili nəzərə almayın.
                    
                    Hörmətlə,
                    University Management System
                    """.formatted(data.getOrDefault("token", ""));

            case "APPEAL_REPLY" -> """
                    Hörmətli tələbə,
                    
                    Apellyasiya müraciətinizə cavab gəldi.
                    Apellyasiya ID: %s
                    Cavab: %s
                    
                    Ətraflı məlumat üçün sistemə daxil olun.
                    
                    Hörmətlə,
                    University Management System
                    """.formatted(
                    data.getOrDefault("appealId", ""),
                    data.getOrDefault("reply", ""));

            case "NEW_MATERIAL" -> """
                    Hörmətli tələbə,
                    
                    "%s" fənni üçün yeni tədris materialı əlavə edildi.
                    Material: %s
                    
                    Sisteme daxil olaraq materialı yükləyə bilərsiniz.
                    
                    Hörmətlə,
                    University Management System
                    """.formatted(
                    data.getOrDefault("subjectName", ""),
                    data.getOrDefault("materialName", ""));

            default -> "Yeni bildiriş var. Sisteme daxil olun.";
        };
    }

    public List<NotificationLog> getLogsByEmail(String email) {
        return logRepository.findByRecipientEmail(email);
    }

    public List<NotificationLog> getFailedLogs() {
        return logRepository.findByStatus(NotificationStatus.FAILED);
    }
}
