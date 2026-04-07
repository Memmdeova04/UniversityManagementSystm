package org.example.notificationservice.dto;

import lombok.Data;
import java.util.Map;

@Data
public class NotificationEvent {
    private String type;         // WELCOME_NEW_USER, PASSWORD_RESET, APPEAL_REPLY, NEW_MATERIAL
    private String email;
    private Map<String, String> data; // əlavə məlumatlar (token, password, appealId, materialName...)
}