
package com.hcl.notification_service.controller;

import org.springframework.web.bind.annotation.*;
import com.hcl.notification_service.service.NotificationService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/send")
    public String sendNotification(@RequestBody String message) {

        return notificationService.send(message);
    }
}
