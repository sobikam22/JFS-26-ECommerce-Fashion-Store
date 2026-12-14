# Design patterns and Java concepts used in the capstone

| Pattern or concept | Where | Why it is used |
|---|---|---|
| **Strategy** | `shipping/ShippingCostStrategy`, `StandardShipping`, `ExpressShipping` | Shipping price rules are interchangeable. A new rule is a new class, and `OrderService` is not edited |
| **Factory** | `ShippingStrategyFactory`, `PaymentGatewayFactory` | Turns the text in a request ("EXPRESS", "UPI") into the right object. Spring injects every implementation, so nothing needs registering by hand |
| **Adapter** | `CardPaymentAdapter`, `UpiPaymentAdapter` over `payment/external/*` | The outside SDKs use paise, doubles and numeric codes. The adapters translate them to our `PaymentGateway` interface and `BigDecimal` |
| **Builder** | `Order.builder()` | An order has many parts. The builder fills them step by step and refuses to build an incomplete order |
| **Interfaces / polymorphism** | `ShippingCostStrategy`, `PaymentGateway` | `OrderService` depends on the interface, never on a concrete class (Dependency Inversion) |
| **Encapsulation** | `Variant.reduceStock()` | The "cannot sell more than stock" rule lives with the data it protects |
| **Records** | all DTOs, `PaymentResult` | Immutable data carriers with no boilerplate |
| **Streams** | `ReportService.getBestsellers` | filter, flatMap, groupingBy, map, sorted, limit |
| **Optional** | `orElseThrow` in services and factories | No null checks, a clear error when something is missing |
| **Custom exceptions** | `exception/*` + `GlobalExceptionHandler` | One exception per business failure, mapped to one HTTP status |
| **Transactions** | `@Transactional` on `createOrder` | Stock, shipping, payment and order saved together or not at all |
| **Optimistic locking** | `@Version` on `Variant` | Two buyers of the last item: the second gets a 409 |
| **Constants** | `StoreConstants` | No magic numbers in the code |

## Known limits (be ready to say these in an interview)
- The payment call happens inside the database transaction. If the database failed after a successful charge, money would be taken without an order. A production system would use a saga or outbox pattern.
- The bestseller report loads all orders into memory. With real data it should be a SQL `GROUP BY`, like `queries.sql` Q1.
