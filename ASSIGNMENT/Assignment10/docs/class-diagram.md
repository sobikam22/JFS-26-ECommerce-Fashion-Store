# Class diagrams

## Before
```mermaid
classDiagram
    class RegistrationManager {
        -Map database
        +register(name, email)
    }
```

## After
```mermaid
classDiagram
    class RegistrationService {
        +register(Student) double
    }
    class StudentRepository {
        <<interface>>
        +save(Student)
        +count() int
    }
    class Notifier {
        <<interface>>
        +sendWelcome(Student)
    }
    class FeeStrategy {
        <<interface>>
        +apply(double) double
    }
    RegistrationService --> StudentValidator
    RegistrationService --> StudentRepository
    RegistrationService --> Notifier
    RegistrationService --> FeeStrategy
    StudentRepository <|.. InMemoryStudentRepository
    Notifier <|.. EmailNotifier
    FeeStrategy <|.. RegularFee
    FeeStrategy <|.. ScholarshipFee
```
