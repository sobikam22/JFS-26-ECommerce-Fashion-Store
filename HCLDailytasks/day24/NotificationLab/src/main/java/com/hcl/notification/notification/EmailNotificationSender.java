
package com.hcl.notification.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
@Primary
public class EmailNotificationSender implements NotificationSender {

    public EmailNotificationSender() {
        System.out.println("EmailNotificationSender constructor called");
    }

    @Override
    public void sendNotification(String message) {
        System.out.println("Email Notification: " + message);
    }

    @PostConstruct
    public void initialize() {
        System.out.println("Email Sender initialized");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("Email Sender destroyed");
    }
}
