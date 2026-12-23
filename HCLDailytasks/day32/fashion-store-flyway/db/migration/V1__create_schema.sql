-- V1: base schema for the Fashion Store. Table and column names match the JPA entities exactly,
-- so Hibernate's ddl-auto=validate passes. Never edit this file after it has run: add V3, V4... instead.

CREATE TABLE category (
    category_id BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(80) NOT NULL,
    parent_id   BIGINT      NULL,
    PRIMARY KEY (category_id),
    CONSTRAINT uk_category_name   UNIQUE (name),
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES category (category_id)
) ENGINE = InnoDB;

CREATE TABLE product (
    product_id  BIGINT        NOT NULL AUTO_INCREMENT,
    name        VARCHAR(150)  NOT NULL,
    description VARCHAR(1000) NULL,
    category_id BIGINT        NOT NULL,
    is_active   BOOLEAN       NOT NULL DEFAULT TRUE,   -- soft delete flag
    created_at  DATETIME(6)   NOT NULL,
    PRIMARY KEY (product_id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (category_id)
) ENGINE = InnoDB;

CREATE TABLE variant (
    variant_id BIGINT         NOT NULL AUTO_INCREMENT,
    product_id BIGINT         NOT NULL,
    sku        VARCHAR(40)    NOT NULL,
    size       VARCHAR(10)    NOT NULL,
    colour     VARCHAR(30)    NOT NULL,
    price      DECIMAL(12, 2) NOT NULL,
    stock_qty  INT            NOT NULL,
    version    BIGINT         NOT NULL DEFAULT 0,       -- @Version: optimistic locking
    PRIMARY KEY (variant_id),
    CONSTRAINT uk_variant_sku     UNIQUE (sku),
    CONSTRAINT fk_variant_product FOREIGN KEY (product_id) REFERENCES product (product_id) ON DELETE CASCADE,
    CONSTRAINT chk_variant_price  CHECK (price > 0),
    CONSTRAINT chk_variant_stock  CHECK (stock_qty >= 0)
) ENGINE = InnoDB;

CREATE TABLE orders (                                  -- "orders" because ORDER is a reserved SQL word
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    customer_email    VARCHAR(255)   NOT NULL,
    shipping_address  VARCHAR(255)   NOT NULL,
    shipping_method   VARCHAR(20)    NOT NULL,
    shipping_fee      DECIMAL(12, 2) NOT NULL,
    total_amount      DECIMAL(12, 2) NOT NULL,
    status            VARCHAR(30)    NOT NULL,
    payment_reference VARCHAR(60)    NULL,
    order_date        DATETIME(6)    NOT NULL,
    delivered_at      DATETIME(6)    NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE order_item (
    order_item_id BIGINT         NOT NULL AUTO_INCREMENT,
    order_id      BIGINT         NOT NULL,
    variant_id    BIGINT         NOT NULL,
    quantity      INT            NOT NULL,
    unit_price    DECIMAL(12, 2) NOT NULL,             -- price at the time of purchase
    PRIMARY KEY (order_item_id),
    CONSTRAINT fk_order_item_order   FOREIGN KEY (order_id)   REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_item_variant FOREIGN KEY (variant_id) REFERENCES variant (variant_id),
    CONSTRAINT chk_order_item_qty    CHECK (quantity > 0)
) ENGINE = InnoDB;
