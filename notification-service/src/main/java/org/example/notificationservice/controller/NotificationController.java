package org.example.notificationservice.controller;



import lombok.RequiredArgsConstructor;
import org.example.notificationservice.entity.NotificationLog;
import org.example.notificationservice.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/logs")
    public ResponseEntity<List<NotificationLog>> getLogsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(notificationService.getLogsByEmail(email));
    }

    @GetMapping("/logs/failed")
    public ResponseEntity<List<NotificationLog>> getFailedLogs() {
        return ResponseEntity.ok(notificationService.getFailedLogs());
    }
}