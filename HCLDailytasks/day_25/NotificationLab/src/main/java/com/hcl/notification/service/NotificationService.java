
package com.hcl.notification.service;

import com.hcl.notification.notification.NotificationSender;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationSender defaultSender;
    private final NotificationSender smsSender;

    // Constructor Injection
    public NotificationService(
            NotificationSender defaultSender,
            @Qualifier("smsNotificationSender")
            NotificationSender smsSender) {

        this.defaultSender = defaultSender;
        this.smsSender = smsSender;
    }

    public void sendDefaultNotification(String message) {
        defaultSender.sendNotification(message);
    }

    public void sendSmsNotification(String message) {
        smsSender.sendNotification(message);
    }
}
