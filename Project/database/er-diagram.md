# JFS-26 E-Commerce Fashion Store: ER Diagram

```mermaid
erDiagram
    CATEGORY ||--o{ PRODUCT : contains
    CATEGORY ||--o{ CATEGORY : parent_of
    PRODUCT ||--|{ VARIANT : has
    PRODUCT ||--o{ IMAGE : shows
    APP_USER ||--o| CART : owns
    APP_USER ||--o{ WISHLIST : saves
    PRODUCT ||--o{ WISHLIST : saved_in
    CART ||--o{ CART_ITEM : holds
    VARIANT ||--o{ CART_ITEM : added_as
    APP_USER ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_ITEM : contains
    VARIANT ||--o{ ORDER_ITEM : sold_as
    ORDER_ITEM ||--o| RETURN_REQUEST : returned_via
    APP_USER ||--o{ RETURN_REQUEST : decides

    APP_USER {
        bigint user_id PK
        varchar email UK
        varchar password_hash
        varchar role
    }
    CATEGORY {
        bigint category_id PK
        varchar name UK
        bigint parent_id FK
    }
    PRODUCT {
        bigint product_id PK
        bigint category_id FK
        varchar name
        boolean is_active
    }
    VARIANT {
        bigint variant_id PK
        bigint product_id FK
        varchar sku UK
        varchar size
        varchar colour
        decimal price
        int stock_qty
        bigint version
    }
    IMAGE {
        bigint image_id PK
        bigint product_id FK
        varchar url
    }
    WISHLIST {
        bigint user_id PK,FK
        bigint product_id PK,FK
    }
    CART {
        bigint cart_id PK
        bigint user_id FK,UK
    }
    CART_ITEM {
        bigint cart_item_id PK
        bigint cart_id FK
        bigint variant_id FK
        int quantity
    }
    ORDERS {
        bigint order_id PK
        bigint user_id FK
        varchar status
        decimal total_amount
        datetime delivered_at
    }
    ORDER_ITEM {
        bigint order_item_id PK
        bigint order_id FK
        bigint variant_id FK
        int quantity
        decimal unit_price
    }
    RETURN_REQUEST {
        bigint return_id PK
        bigint order_item_id FK,UK
        varchar status
        bigint decided_by FK
        decimal refund_amount
    }
```
