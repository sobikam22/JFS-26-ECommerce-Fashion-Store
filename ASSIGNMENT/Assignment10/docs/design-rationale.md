# Design rationale

## 1. Single Responsibility violation
`RegistrationManager` has three reasons to change: validation rules, data storage and email delivery. These are now in `StudentValidator`, `StudentRepository` and `Notifier`. `RegistrationService` only coordinates them.

## 2. Strategy
`RegularFee` and `ScholarshipFee` are interchangeable implementations of `FeeStrategy`. A new fee rule needs a new class, with no change to the service.

## 3. Constructor injection
The service receives `StudentRepository`, `Notifier` and `FeeStrategy` through its constructor and never creates them. Implementations can be swapped or faked in tests.

## 4. Pattern use cases
| Pattern | Appropriate use case | In this code |
|---|---|---|
| Factory | Create an email, SMS or push notifier from the student's chosen channel | Not implemented |
| Adapter | Make a third-party SMS SDK with a different method signature fit `Notifier` | Not implemented |
| Repository | Hide how students are stored, so memory can be replaced by a database | `StudentRepository` |
| Builder | Construct a student profile with many optional fields | Not implemented; `Student` has only three |

## 5. Why unnecessary patterns hurt
Each pattern adds classes, interfaces and indirection. Without a real need, readers must open several files to follow one simple action, changes touch more places, and guessed future requirements may never arrive. For example, a Factory that only ever creates one class adds nothing over calling its constructor. Start simple and add a pattern when variation or a testing need actually appears.
