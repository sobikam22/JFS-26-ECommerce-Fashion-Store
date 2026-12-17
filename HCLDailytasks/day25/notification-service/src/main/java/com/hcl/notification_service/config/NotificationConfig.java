
package com.hcl.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;

import com.hcl.notification_service.service.NotificationSender;

@Configuration
public class NotificationConfig {

    @Bean
    @ConditionalOnMissingBean(NotificationSender.class)
    public NotificationSender notificationSender() {

        return message ->
            System.out.println("Default Notification: " + message);
    }
}
