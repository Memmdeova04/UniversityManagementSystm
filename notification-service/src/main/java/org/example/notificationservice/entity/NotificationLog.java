package org.example.notificationservice.entity;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.notificationservice.util.NotificationStatus;

@Entity
@Table(name = "notification_logs")
@Getter
@Setter
public class NotificationLog extends BaseEntity {

    @Column(nullable = false)
    private String recipientEmail;

    @Column(nullable = false)
    private String type; // WELCOME_NEW_USER, PASSWORD_RESET, APPEAL_REPLY, NEW_MATERIAL

    @Column(columnDefinition = "TEXT")
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status = NotificationStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;
}