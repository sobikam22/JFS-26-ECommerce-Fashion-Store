# Day 26 – Spring Boot Fundamentals

## Project: Notification Service

A Spring Boot application demonstrating auto-configuration, conditional beans, dependency injection, externalized configuration, Spring Profiles, DevTools, and Spring Boot Actuator.

## Tech Stack
- Java 21
- Spring Boot 4.1.3
- Maven
- Spring Web MVC
- Spring Boot Actuator
- Spring Boot DevTools
- YAML Configuration

## Project Structure

```text
notification-service/
├── src/main/java/com/hcl/notification_service/
│   ├── controller/
│   │   └── NotificationController.java
│   ├── service/
│   │   ├── NotificationService.java
│   │   └── NotificationSender.java
│   ├── config/
│   │   ├── NotificationConfig.java
│   │   └── NotificationProperties.java
│   └── NotificationServiceApplication.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   └── application-prod.yml
└── pom.xml
```

## Features

1. Spring Boot auto-configuration.
2. Conditional bean creation using `@ConditionalOnMissingBean`.
3. Dependency Injection through constructors.
4. REST API using Spring Web MVC.
5. Externalized configuration using `application.yml`.
6. Configuration binding using `@ConfigurationProperties`.
7. Development and Production profiles.
8. Application monitoring using Spring Boot Actuator.
9. Automatic restart support using DevTools.

## REST API

**Send Notification**

- Method: POST
- URL: `/api/notifications/send`
- Content-Type: `text/plain`

Example request:

```text
Hello Spring Boot
```

Example response:

```text
Notification sent by Development Team. Max retries configured: 2
```

## Profile Configuration

| Setting | DEV | PROD |
|---|---|---|
| Sender | Development Team | Production Team |
| Max Retries | 2 | 5 |
| Enabled | true | true |

Run Development:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

Run Production:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
```

## Actuator Health Check

Endpoint:

```text
http://localhost:8080/actuator/health
```

Expected status:

```json
{
  "status": "UP"
}
```

## Build

```powershell
.\mvnw.cmd clean compile
```

## Learning Outcomes

- Understood Spring Boot starters and auto-configuration.
- Implemented conditional beans.
- Practiced constructor-based Dependency Injection.
- Implemented layered application architecture.
- Externalized configuration using YAML.
- Switched between development and production profiles.
- Monitored application health using Actuator.

## Day 26 Status

Completed – Spring Boot Fundamentals.