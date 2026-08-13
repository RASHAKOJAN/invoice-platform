package com.invoiceplatform.notification.web;

import com.invoiceplatform.notification.domain.Notification;
import com.invoiceplatform.notification.repository.NotificationRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Read-only audit log of notifications sent")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    @GetMapping
    public List<Notification> listNotifications() {
        return notificationRepository.findAll();
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("notification-service is up");
    }
}
