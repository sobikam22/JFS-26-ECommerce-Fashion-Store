-- =====================================================================
-- JFS-26 E-Commerce Fashion Store : schema.sql  (MySQL 8.0.16+)
-- Entities: app_user, category, product, variant, image, wishlist,
--           cart, cart_item, orders, order_item, return_request
-- Rules:    money = DECIMAL(12,2) (NFR-06), dates in UTC (NFR-06),
--           optimistic locking via variant.version (NFR-05)
-- NOTE: table is called "orders" because ORDER is a reserved word.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS fashion_store_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE fashion_store_db;

-- ---------------------------------------------------------------------
-- Users (FR: roles Admin / Customer / Support)
-- ---------------------------------------------------------------------
CREATE TABLE app_user (
    user_id        BIGINT        NOT NULL AUTO_INCREMENT,
    email          VARCHAR(100)  NOT NULL,
    password_hash  VARCHAR(100)  NOT NULL,              -- BCrypt hash, never plain text (NFR-02)
    full_name      VARCHAR(100)  NOT NULL,
    role           VARCHAR(20)   NOT NULL DEFAULT 'CUSTOMER',
    created_at     DATETIME      NOT NULL DEFAULT (UTC_TIMESTAMP()),
    CONSTRAINT pk_app_user      PRIMARY KEY (user_id),
    CONSTRAINT uq_app_user_mail UNIQUE (email),
    CONSTRAINT chk_app_user_role CHECK (role IN ('ADMIN', 'CUSTOMER', 'SUPPORT'))
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Catalogue (FR1)
-- ---------------------------------------------------------------------
CREATE TABLE category (
    category_id  BIGINT        NOT NULL AUTO_INCREMENT,
    name         VARCHAR(80)   NOT NULL,
    parent_id    BIGINT        NULL,                    -- Men > Shirts (self reference)
    CONSTRAINT pk_category        PRIMARY KEY (category_id),
    CONSTRAINT uq_category_name   UNIQUE (name),
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id)
        REFERENCES category (category_id) ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE product (
    product_id   BIGINT        NOT NULL AUTO_INCREMENT,
    category_id  BIGINT        NOT NULL,
    name         VARCHAR(150)  NOT NULL,
    description  TEXT          NULL,
    is_active    BOOLEAN       NOT NULL DEFAULT TRUE,   -- soft delete: hide instead of DELETE
    created_at   DATETIME      NOT NULL DEFAULT (UTC_TIMESTAMP()),
    CONSTRAINT pk_product          PRIMARY KEY (product_id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id)
        REFERENCES category (category_id) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- One product -> many size/colour variants. Price and stock live HERE.
CREATE TABLE variant (
    variant_id  BIGINT         NOT NULL AUTO_INCREMENT,
    product_id  BIGINT         NOT NULL,
    sku         VARCHAR(40)    NOT NULL,
    size        VARCHAR(10)    NOT NULL,                -- S, M, L, XL ...
    colour      VARCHAR(30)    NOT NULL,
    price       DECIMAL(12,2)  NOT NULL,
    stock_qty   INT            NOT NULL DEFAULT 0,
    version     BIGINT         NOT NULL DEFAULT 0,      -- JPA @Version (optimistic locking)
    CONSTRAINT pk_variant         PRIMARY KEY (variant_id),
    CONSTRAINT uq_variant_sku     UNIQUE (sku),
    CONSTRAINT uq_variant_combo   UNIQUE (product_id, size, colour),
    CONSTRAINT chk_variant_price  CHECK (price > 0),
    CONSTRAINT chk_variant_stock  CHECK (stock_qty >= 0),   -- stock can never go negative
    CONSTRAINT fk_variant_product FOREIGN KEY (product_id)
        REFERENCES product (product_id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

CREATE TABLE image (
    image_id    BIGINT        NOT NULL AUTO_INCREMENT,
    product_id  BIGINT        NOT NULL,
    url         VARCHAR(500)  NOT NULL,
    is_primary  BOOLEAN       NOT NULL DEFAULT FALSE,
    sort_order  INT           NOT NULL DEFAULT 0,
    CONSTRAINT pk_image         PRIMARY KEY (image_id),
    CONSTRAINT fk_image_product FOREIGN KEY (product_id)
        REFERENCES product (product_id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Wishlist and cart (FR3)
-- ---------------------------------------------------------------------
-- Many-to-many junction: a user saves many products, a product is saved by many users.
CREATE TABLE wishlist (
    user_id     BIGINT    NOT NULL,
    product_id  BIGINT    NOT NULL,
    added_at    DATETIME  NOT NULL DEFAULT (UTC_TIMESTAMP()),
    CONSTRAINT pk_wishlist         PRIMARY KEY (user_id, product_id),   -- composite key blocks duplicates
    CONSTRAINT fk_wishlist_user    FOREIGN KEY (user_id)
        REFERENCES app_user (user_id) ON DELETE CASCADE,
    CONSTRAINT fk_wishlist_product FOREIGN KEY (product_id)
        REFERENCES product (product_id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE cart (
    cart_id     BIGINT    NOT NULL AUTO_INCREMENT,
    user_id     BIGINT    NOT NULL,
    created_at  DATETIME  NOT NULL DEFAULT (UTC_TIMESTAMP()),
    CONSTRAINT pk_cart      PRIMARY KEY (cart_id),
    CONSTRAINT uq_cart_user UNIQUE (user_id),                           -- one cart per user (1:1)
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id)
        REFERENCES app_user (user_id) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE cart_item (
    cart_item_id  BIGINT  NOT NULL AUTO_INCREMENT,
    cart_id       BIGINT  NOT NULL,
    variant_id    BIGINT  NOT NULL,
    quantity      INT     NOT NULL,
    CONSTRAINT pk_cart_item         PRIMARY KEY (cart_item_id),
    CONSTRAINT uq_cart_item_variant UNIQUE (cart_id, variant_id),       -- same variant = increase quantity
    CONSTRAINT chk_cart_item_qty    CHECK (quantity > 0),
    CONSTRAINT fk_cart_item_cart    FOREIGN KEY (cart_id)
        REFERENCES cart (cart_id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_item_variant FOREIGN KEY (variant_id)
        REFERENCES variant (variant_id) ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Orders (FR4, FR5)
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    order_id          BIGINT         NOT NULL AUTO_INCREMENT,
    user_id           BIGINT         NOT NULL,
    status            VARCHAR(20)    NOT NULL DEFAULT 'PLACED',
    shipping_address  VARCHAR(500)   NOT NULL,          -- snapshot: must not change if the user edits a profile later
    shipping_fee      DECIMAL(12,2)  NOT NULL DEFAULT 0.00,
    total_amount      DECIMAL(12,2)  NOT NULL,          -- deliberate snapshot of items + fee at purchase time
    payment_ref       VARCHAR(60)    NULL,              -- mock gateway reference
    placed_at         DATETIME       NOT NULL DEFAULT (UTC_TIMESTAMP()),
    delivered_at      DATETIME       NULL,              -- the 7-day return window starts here (FR6)
    CONSTRAINT pk_orders        PRIMARY KEY (order_id),
    CONSTRAINT chk_orders_fee   CHECK (shipping_fee >= 0),
    CONSTRAINT chk_orders_total CHECK (total_amount >= 0),
    CONSTRAINT chk_orders_status CHECK (status IN
        ('PLACED', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'RETURN_REQUESTED', 'RETURNED')),
    CONSTRAINT fk_orders_user   FOREIGN KEY (user_id)
        REFERENCES app_user (user_id) ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE order_item (
    order_item_id  BIGINT         NOT NULL AUTO_INCREMENT,
    order_id       BIGINT         NOT NULL,
    variant_id     BIGINT         NOT NULL,
    quantity       INT            NOT NULL,
    unit_price     DECIMAL(12,2)  NOT NULL,             -- price AT PURCHASE, not today's price
    CONSTRAINT pk_order_item         PRIMARY KEY (order_item_id),
    CONSTRAINT uq_order_item_variant UNIQUE (order_id, variant_id),
    CONSTRAINT chk_order_item_qty    CHECK (quantity > 0),
    CONSTRAINT chk_order_item_price  CHECK (unit_price > 0),
    CONSTRAINT fk_order_item_order   FOREIGN KEY (order_id)
        REFERENCES orders (order_id) ON DELETE CASCADE,
    CONSTRAINT fk_order_item_variant FOREIGN KEY (variant_id)
        REFERENCES variant (variant_id) ON DELETE RESTRICT   -- a sold variant cannot be deleted
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Returns and refunds (FR6, FR7)
-- ---------------------------------------------------------------------
CREATE TABLE return_request (
    return_id      BIGINT         NOT NULL AUTO_INCREMENT,
    order_item_id  BIGINT         NOT NULL,
    quantity       INT            NOT NULL,
    reason         VARCHAR(500)   NOT NULL,
    status         VARCHAR(20)    NOT NULL DEFAULT 'REQUESTED',
    requested_at   DATETIME       NOT NULL DEFAULT (UTC_TIMESTAMP()),
    decided_by     BIGINT         NULL,                 -- the Support user who approved or rejected
    decided_at     DATETIME       NULL,
    refund_amount  DECIMAL(12,2)  NULL,
    CONSTRAINT pk_return_request       PRIMARY KEY (return_id),
    CONSTRAINT uq_return_order_item    UNIQUE (order_item_id),
    CONSTRAINT chk_return_qty          CHECK (quantity > 0),
    CONSTRAINT chk_return_status       CHECK (status IN ('REQUESTED', 'APPROVED', 'REJECTED', 'REFUNDED')),
    CONSTRAINT chk_return_refund       CHECK (refund_amount IS NULL OR refund_amount >= 0),
    CONSTRAINT fk_return_order_item    FOREIGN KEY (order_item_id)
        REFERENCES order_item (order_item_id) ON DELETE RESTRICT,
    CONSTRAINT fk_return_decided_by    FOREIGN KEY (decided_by)
        REFERENCES app_user (user_id) ON DELETE SET NULL
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Indexes (each justified by a specific query)
-- ---------------------------------------------------------------------
-- FR2: WHERE size = ? AND colour = ? AND price BETWEEN ? AND ?
CREATE INDEX idx_variant_filter ON variant (size, colour, price);

-- "My orders" screen: WHERE user_id = ? ORDER BY placed_at DESC
CREATE INDEX idx_orders_user_placed ON orders (user_id, placed_at);

-- (InnoDB already indexes every foreign key column automatically.)

-- ---------------------------------------------------------------------
-- Reporting view (FR8: admin sales by category)
-- ---------------------------------------------------------------------
CREATE OR REPLACE VIEW v_sales_by_category AS
SELECT  c.category_id,
        c.name                          AS category_name,
        SUM(oi.quantity)                AS units_sold,
        SUM(oi.quantity * oi.unit_price) AS revenue
FROM    order_item oi
JOIN    orders   o ON o.order_id   = oi.order_id
JOIN    variant  v ON v.variant_id = oi.variant_id
JOIN    product  p ON p.product_id = v.product_id
JOIN    category c ON c.category_id = p.category_id
WHERE   o.status IN ('PAID', 'SHIPPED', 'DELIVERED')
GROUP BY c.category_id, c.name;
