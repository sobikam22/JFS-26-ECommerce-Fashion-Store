# Day 38 — SOLID Principles

Practice repository for the HCL Java Full Stack daily task.

## Learning goals
- Understand SRP, OCP, LSP, ISP and DIP.
- Identify one design violation for each principle.
- Refactor each example and explain why the design is better.
- Connect SOLID to Spring Boot and the Mentor–Mentee project.

## How to run
These examples use plain Java and require JDK 17 or later.

From this directory, compile and run an example:

```powershell
javac -d out src\main\java\day38\srp\*.java
java -cp out day38.srp.SrpDemo
```

Change `srp` to `ocp`, `lsp`, `isp` or `dip` to run another example.

## Principle summary

| Principle | Meaning | Practical signal |
|---|---|---|
| SRP | A class should have one responsibility / one reason to change. | Separate request handling, business logic and persistence. |
| OCP | Open for extension, closed for modification. | Add a new behavior through an abstraction rather than editing a growing conditional. |
| LSP | A subtype must be usable wherever its base type is expected without breaking behavior. | Do not make a subtype weaken preconditions or violate promised behavior. |
| ISP | Prefer small, focused interfaces. | Do not force a class to implement methods it cannot meaningfully support. |
| DIP | High-level policy should depend on abstractions, not concrete details. | Inject an interface into a service; Spring can provide its implementation. |

## SOLID Clinic
Each package contains:
- `Violation.java` — an intentionally problematic design.
- `Refactored.java` — one possible improvement.
- `Demo.java` — a small runnable demonstration.

Review both versions and be ready to explain:
1. What is the violation?
2. What change in requirements would make the original code painful?
3. How does the refactor address the problem?
4. What trade-off or limitation remains?

## Spring Boot connections

- **SRP:** `AuthController` handles HTTP requests, `AuthService` owns authentication use cases, and `UserRepository` handles persistence.
- **OCP:** A `NotificationSender` interface can support email or SMS implementations without changing the service that uses it.
- **LSP:** Any implementation of a repository or payment-provider contract must honor the behavior promised by that contract.
- **ISP:** Keep interfaces focused, such as separating read-only operations from write operations when clients need different capabilities.
- **DIP:** `AuthService` should depend on an abstraction such as `UserRepository`, not instantiate a concrete database class. Spring constructor injection supplies the implementation.

## README task — use examples from your own project

Replace the placeholders below with real classes and methods from your Mentor–Mentee project. Verify names against your current source code.

### SRP
- **Project example:** `AuthController` and `AuthService`.
- **Why it fits:** The controller handles HTTP concerns while the service handles authentication business rules.
- **Evidence:** Add the relevant file paths and method names.

### OCP
- **Project example:** [Choose a real extension point or strategy in your code.]
- **Why it fits:** [Explain how a new behavior can be added without modifying stable client code.]
- **Evidence:** [File paths and method names.]

### LSP
- **Project example:** [Choose a real inheritance relationship, if one exists.]
- **Why it fits:** [Explain how each subtype preserves the parent contract.]
- **Evidence:** [File paths and method names.]
- **Note:** Do not invent an inheritance example. If your project has no meaningful subtype, state that and use a carefully designed example from this practice folder.

### ISP
- **Project example:** [Choose a real focused interface from your code.]
- **Why it fits:** [Explain why implementers are not forced to provide irrelevant methods.]
- **Evidence:** [File paths and method names.]

### DIP
- **Project example:** `AuthService` depending on `UserRepository`.
- **Why it fits:** The service uses a repository abstraction and Spring injects the implementation.
- **Evidence:** Add the constructor and repository interface file paths.

## Important
The practice examples are standalone teaching samples. They are not intended to be copied into the production Mentor–Mentee project without adapting them to its existing design.
