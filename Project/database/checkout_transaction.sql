-- =====================================================================
-- Checkout transaction demo (NFR-P1: reserve stock, release on failure)
-- Run AFTER fashion_schema.sql and your seed.sql.
-- Replace variant ids 1 and 2 and user id 1 with real ids from your seed data.
-- =====================================================================
USE fashion_store_db;

-- ---- A) SUCCESS: both items in stock -> COMMIT ----------------------
START TRANSACTION;

-- Atomic "check and decrement": the WHERE clause is the stock check.
UPDATE variant
SET    stock_qty = stock_qty - 2, version = version + 1
WHERE  variant_id = 1 AND stock_qty >= 2;
SELECT ROW_COUNT() AS rows_updated_item1;      -- 1 = reserved, 0 = not enough stock -> ROLLBACK

UPDATE variant
SET    stock_qty = stock_qty - 1, version = version + 1
WHERE  variant_id = 2 AND stock_qty >= 1;
SELECT ROW_COUNT() AS rows_updated_item2;

INSERT INTO orders (user_id, shipping_address, shipping_fee, total_amount)
VALUES (1, '12 Gandhi Road, Coimbatore', 99.00, 0.00);
SET @order_id = LAST_INSERT_ID();

-- unit_price is copied from the variant at this moment (price snapshot)
INSERT INTO order_item (order_id, variant_id, quantity, unit_price)
SELECT @order_id, variant_id, 2, price FROM variant WHERE variant_id = 1;
INSERT INTO order_item (order_id, variant_id, quantity, unit_price)
SELECT @order_id, variant_id, 1, price FROM variant WHERE variant_id = 2;

UPDATE orders o
SET    o.total_amount = o.shipping_fee +
       (SELECT SUM(quantity * unit_price) FROM order_item WHERE order_id = @order_id)
WHERE  o.order_id = @order_id;

COMMIT;

-- ---- B) FAILURE: second item has too little stock -> ROLLBACK -------
-- Check stock before and after: the first decrement must be undone.
SELECT variant_id, stock_qty FROM variant WHERE variant_id IN (1, 2);

START TRANSACTION;
UPDATE variant SET stock_qty = stock_qty - 1, version = version + 1
WHERE  variant_id = 1 AND stock_qty >= 1;               -- succeeds

UPDATE variant SET stock_qty = stock_qty - 9999, version = version + 1
WHERE  variant_id = 2 AND stock_qty >= 9999;            -- matches 0 rows: not enough stock
SELECT ROW_COUNT() AS rows_updated;                     -- 0 -> the app decides to roll back

ROLLBACK;

SELECT variant_id, stock_qty FROM variant WHERE variant_id IN (1, 2);   -- same as before B
