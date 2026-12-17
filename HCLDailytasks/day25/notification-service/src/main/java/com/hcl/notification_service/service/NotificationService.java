
package com.hcl.notification_service.service;

import org.springframework.stereotype.Service;
import com.hcl.notification_service.config.NotificationProperties;

@Service
public class NotificationService {

    private final NotificationSender notificationSender;
    private final NotificationProperties properties;

    public NotificationService(
            NotificationSender notificationSender,
            NotificationProperties properties) {

        this.notificationSender = notificationSender;
        this.properties = properties;
    }

    public String send(String message) {

        if (!properties.isEnabled()) {
            return "Notifications are disabled!";
        }

        notificationSender.sendNotification(message);

        return "Notification sent by "
                + properties.getSender()
                + ". Max retries configured: "
                + properties.getMaxRetries();
    }
}
