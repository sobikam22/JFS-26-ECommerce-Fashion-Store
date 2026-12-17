
package com.hcl.notification;

import com.hcl.notification.config.AppConfig;
import com.hcl.notification.config.LabMetadata;
import com.hcl.notification.scope.ScopeDemo;
import com.hcl.notification.service.NotificationService;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class NotificationLabApplication {

    public static void main(String[] args) {

        System.out.println("Starting NotificationLab...");

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(AppConfig.class)) {

            System.out.println("\n--- PROJECT INFORMATION ---");

            LabMetadata metadata =
                    context.getBean(LabMetadata.class);

            metadata.display();

            System.out.println("\n--- NOTIFICATION DEMO ---");

            NotificationService service =
                    context.getBean(NotificationService.class);

            service.sendDefaultNotification(
                    "Welcome to Spring Core!"
            );

            service.sendSmsNotification(
                    "Your OTP is 123456"
            );

            System.out.println("\n--- BEAN SCOPE DEMO ---");

            ScopeDemo scopeDemo =
                    context.getBean(ScopeDemo.class);

            scopeDemo.demonstrateScopes();

            System.out.println("\nApplication execution completed.");
        }

        System.out.println("\nSpring Container closed.");
    }
}
