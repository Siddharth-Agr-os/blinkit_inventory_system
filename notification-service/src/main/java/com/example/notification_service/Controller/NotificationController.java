package com.example.notification_service.Controller;

import com.example.notification_service.dto.ItemAddNotificationRequest;
import com.example.notification_service.service.MailService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final MailService mailService;
    public NotificationController(MailService mailService) {
        this.mailService = mailService;
    }

    @PostMapping("/item-added")
    public ResponseEntity<String> itemAddedNotification(
            @Valid @RequestBody ItemAddNotificationRequest request
            ) {
        mailService.SendItemNotification(request);
        return ResponseEntity.ok("Notification sent successfully");
    }
}
