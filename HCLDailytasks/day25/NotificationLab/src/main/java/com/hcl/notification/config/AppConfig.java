
package com.hcl.notification.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "com.hcl.notification")
public class AppConfig {

    @Bean
    public LabMetadata labMetadata() {

        return new LabMetadata(
                "NotificationLab",
                "Java + Spring Core"
        );
    }
}
