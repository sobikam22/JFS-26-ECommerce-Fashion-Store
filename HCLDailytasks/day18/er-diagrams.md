# Day 18: Entity-Relationship (ER) Diagrams

## 1. Normalised College Registration Schema (3NF)

```mermaid
erDiagram
    DEPARTMENTS ||--o{ FACULTY : employs
    DEPARTMENTS ||--o{ STUDENTS : enrolls
    FACULTY ||--o{ COURSES : teaches
    STUDENTS ||--o{ ENROLLMENTS : registers
    COURSES ||--o{ ENROLLMENTS : includes
    STUDENTS ||--o{ FEE_PAYMENTS : makes

    DEPARTMENTS {
        bigint dept_id PK
        varchar dept_name UK
        varchar dept_hod
    }
    FACULTY {
        bigint faculty_id PK
        bigint dept_id FK
        varchar faculty_name
        varchar faculty_email UK
    }
    STUDENTS {
        bigint student_id PK
        bigint dept_id FK
        varchar student_name
        varchar student_email UK
    }
    COURSES {
        varchar course_code PK
        bigint faculty_id FK
        varchar course_title
        int course_credits
    }
    ENROLLMENTS {
        bigint student_id PK,FK
        varchar course_code PK,FK
        timestamp enrolled_at
    }
    FEE_PAYMENTS {
        bigint payment_id PK
        bigint student_id FK
        decimal amount_paid
        varchar status
        timestamp paid_at
    }
```

### College ER Cardinalities
* `DEPARTMENTS` (`1`) to `FACULTY` (`N`): One department employs many faculty members.
* `DEPARTMENTS` (`1`) to `STUDENTS` (`N`): One department has many students.
* `FACULTY` (`1`) to `COURSES` (`N`): One faculty member teaches many courses.
* `STUDENTS` (`M`) to `COURSES` (`N`) via `ENROLLMENTS`: Many-to-many course enrollment mapped through a junction table.
* `STUDENTS` (`1`) to `FEE_PAYMENTS` (`N`): One student can have one or more payment records.

---

## 2. E-Commerce Fashion Store (`fashion-store`) Core ER Diagram

```mermaid
erDiagram
    USERS ||--o| CARTS : owns
    USERS ||--o{ ORDERS : places
    PRODUCTS ||--o{ PRODUCT_VARIANTS : has
    CARTS ||--o{ CART_ITEMS : contains
    PRODUCT_VARIANTS ||--o{ CART_ITEMS : selected_in
    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCT_VARIANTS ||--o{ ORDER_ITEMS : purchased_as

    USERS {
        bigint id PK
        varchar email UK
        varchar full_name
        varchar role
        timestamp created_at
    }
    PRODUCTS {
        bigint id PK
        varchar name
        varchar description
        varchar category
        decimal base_price
    }
    PRODUCT_VARIANTS {
        bigint id PK
        bigint product_id FK
        varchar sku UK
        varchar size
        varchar color
        decimal price
        int stock_quantity
    }
    CARTS {
        bigint id PK
        bigint user_id FK
        timestamp created_at
        timestamp updated_at
    }
    CART_ITEMS {
        bigint id PK
        bigint cart_id FK
        bigint variant_id FK
        int quantity
        decimal unit_price
    }
    ORDERS {
        bigint id PK
        bigint user_id FK
        varchar customer_name
        varchar customer_email
        decimal total_amount
        varchar status
        timestamp order_date
    }
    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint variant_id FK
        int quantity
        decimal unit_price
    }
```

### Fashion Store ER Relationships & Cardinalities
* `USERS` (`1`) to `CARTS` (`0..1`): Each user has at most one active shopping cart.
* `USERS` (`1`) to `ORDERS` (`N`): A user can place many orders over time.
* `PRODUCTS` (`1`) to `PRODUCT_VARIANTS` (`N`): A product style/catalog entry has variants across sizes, colors, SKUs, and stock counts.
* `CARTS` (`1`) to `CART_ITEMS` (`N`) & `PRODUCT_VARIANTS` (`1`) to `CART_ITEMS` (`N`): `CART_ITEMS` links a cart to specific variants with quantity and price snapshot.
* `ORDERS` (`1`) to `ORDER_ITEMS` (`N`) & `PRODUCT_VARIANTS` (`1`) to `ORDER_ITEMS` (`N`): `ORDER_ITEMS` records line items and locked-in `unit_price` at checkout time.