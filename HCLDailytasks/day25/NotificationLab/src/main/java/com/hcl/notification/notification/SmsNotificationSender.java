
package com.hcl.notification.notification;

import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class SmsNotificationSender implements NotificationSender {

    public SmsNotificationSender() {
        System.out.println("SmsNotificationSender constructor called");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("SMS Notification: " + message);
    }

    @PostConstruct
    public void initialize() {
        System.out.println("SMS Sender initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("SMS Sender destroyed");
    }
}
