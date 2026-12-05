# HCL Java Training - Daily Tasks

This directory contains the progressive daily task implementations completed as part of the HCL Java training curriculum.

| Day        | Topic / Module | Core Concepts Covered | Key Implementation Files |
|:-----------| :--- | :--- | :--- |
| **Day 1**  | System Info & Environment | JVM validation, extracting system properties and OS details | `PlatformInfo.java` |
| **Day 2**  | Arrays & Type Casting | Multi-element data structures, array traversal, safe numeric conversions | Array utility scripts |
| **Day 3**  | Control Flow & Secure Loops | Conditional branching (`if-else`, `switch`), loop controls (`break`/`continue`) | ATM simulator workflow |
| **Day 4**  | OOP & Encapsulation | Private fields, getters/setters, constructor chaining (`this()`), static tracking | `BankAccount.java`, `BankApp.java` |
| **Day 5**  | Inheritance & Polymorphism | Abstract classes, interfaces (`Refundable`), runtime polymorphism | `Payment.java`, `CardPayment.java`, `UpiPayment.java` |
| **Day 6**  | Exception Handling & Recovery | Custom checked/unchecked exceptions, exception chaining, `finally` audit blocks | `InsufficientStockException.java`, `OrderProcessor.java` |
| **Day 7**  | Collections Framework | Dynamic lists (`ArrayList`), unique sets (`HashSet`), sorted trees (`TreeSet`, `Comparable`) | `Product.java`, `InventoryManager.java` |
| **Day 8**  | Maps & Java 8 Streams | Key-value dictionaries (`HashMap`), declarative filtering, revenue aggregation (`Streams`) | `Order.java`, `OrderAnalytics.java` |
| **Day 9**  | Generics & Resource Managem| Day 10 | Memory Management & Garbage Collection | Stack vs heap frames, generational GC, `try-with-resources`, memory lab metrics | `MemoryLabNotes.md`, `MemoryLabDemo.java` |ent | Generic classes/methods, bounded types (`? extends`), `try-with-resources`, `AutoCloseable` | `GenericToolkit.java`, `InMemoryRepository.java`, `CSVDataLoader.java` |
| **Day 10** | Memory Management & Garbage Collection | Stack vs heap frames, generational GC, `try-with-resources`, memory lab metrics | `MemoryLabNotes.md`, `MemoryLabDemo.java` |
| **Day 11** | AI Integration & Code Review | Copilot prompting strategies, AI code review checklist, entity/repository generation, `AI-USAGE.md` | `AI-USAGE.md`, `StudentService.java`, Entity/Repository |
| **Day 12** | Assessment 1 (Core Java Checkpoint) | 30-min warm-up quiz, 3-hr practical console app (2 core flows), tag `v1.0-core-java` | `AssessmentNotes.md`, `ECommerceConsoleApp.java` |
| **Day 13** | Functional Programming | Lambdas, built-in functional interfaces (`Predicate`, `Function`, `Consumer`, `Supplier`), method references, custom `@FunctionalInterface`, `FilterEngine.java` | `FilterEngine.java`, refactored e-commerce strategy code |
| **Day 14** | Streams API & Sales Analytics | Intermediate/terminal ops, Collectors (`groupingBy`, `partitioningBy`, `summarizing`, `joining`), parallel streams | `SalesAnalytics.java`, refactored reports |
| **Day 15** | Optional & java.time API | Safe lookups with Optional (no null returns), custom exceptions, date/time calculations (LocalDateTime, plusMonths) | Day15Main.java, output/img.png |
| **Day 16** | Concurrency Essentials | ExecutorService + Callable + Future, CompletableFuture.allOf + exceptionally, sequential vs. async timing, bulk notifications | PriceAggregator.java, Day16Main.java 
| **Day 17** | Java 9–21 Features & Modern APIs | record compact constructors, sealed interfaces (permits), pattern-matching switch, text blocks, var, List.of/Set.of/Map.of, strip/isBlank/lines/repeat | ModernJavaLab.java |
| **Day 18** | Relational Database Concepts | tables, primary/candidate/foreign keys, 1:1/1:N/M:N relationships, junction tables, 1NF–3NF normalisation, anomalies, RDBMS vs. NoSQL, ER diagrams | normalisation-worksheet.md, er-diagrams.md |