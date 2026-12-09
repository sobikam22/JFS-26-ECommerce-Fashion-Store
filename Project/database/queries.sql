-- =====================================================================
-- JFS-26 Fashion Store : queries.sql  (MySQL 8)
-- Run after fashion_schema.sql and seed.sql.
-- Revenue reports count only PAID, SHIPPED and DELIVERED orders, the same
-- rule as the view v_sales_by_category. Cancelled and unpaid orders are not revenue.
-- =====================================================================
USE fashion_store_db;

-- Q1. Bestsellers: top 5 products by units sold  (JOIN + GROUP BY + ORDER BY + LIMIT)
SELECT  p.product_id,
        p.name,
        SUM(oi.quantity)                  AS units_sold,
        SUM(oi.quantity * oi.unit_price)  AS revenue
FROM    order_item oi
JOIN    orders  o ON o.order_id   = oi.order_id
JOIN    variant v ON v.variant_id = oi.variant_id
JOIN    product p ON p.product_id = v.product_id
WHERE   o.status IN ('PAID', 'SHIPPED', 'DELIVERED')
GROUP BY p.product_id, p.name
ORDER BY units_sold DESC, revenue DESC
LIMIT 5;

-- Q2. Low stock: active variants with 3 or fewer items left  (JOIN + WHERE)
SELECT  p.name, v.sku, v.size, v.colour, v.stock_qty
FROM    variant v
JOIN    product p ON p.product_id = v.product_id
WHERE   v.stock_qty <= 3
  AND   p.is_active = TRUE
ORDER BY v.stock_qty, p.name;

-- Q3. Returns per product  (4-table JOIN + COUNT)
SELECT  p.product_id,
        p.name,
        COUNT(rr.return_id) AS return_count
FROM    return_request rr
JOIN    order_item oi ON oi.order_item_id = rr.order_item_id
JOIN    variant    v  ON v.variant_id     = oi.variant_id
JOIN    product    p  ON p.product_id     = v.product_id
GROUP BY p.product_id, p.name
ORDER BY return_count DESC, p.name;

-- Q4. Revenue by month  (DATE_FORMAT + GROUP BY + HAVING)
-- HAVING filters AFTER grouping (WHERE filters rows BEFORE grouping).
SELECT  DATE_FORMAT(o.placed_at, '%Y-%m')  AS sales_month,
        COUNT(DISTINCT o.order_id)         AS orders_count,
        SUM(oi.quantity * oi.unit_price)   AS revenue
FROM    orders o
JOIN    order_item oi ON oi.order_id = o.order_id
WHERE   o.status IN ('PAID', 'SHIPPED', 'DELIVERED')
GROUP BY DATE_FORMAT(o.placed_at, '%Y-%m')
HAVING  SUM(oi.quantity * oi.unit_price) > 5000
ORDER BY sales_month;

-- Q5a. Sales by category (FR8) from the view
SELECT * FROM v_sales_by_category ORDER BY revenue DESC;

-- Q5b. Sales rolled up to the TOP category: Men / Women / Kids  (SELF JOIN)
-- category is joined to itself: c is the child, parent is its parent row.
-- COALESCE picks the parent name, or the category's own name if it has no parent.
SELECT  COALESCE(parent.name, c.name)      AS top_category,
        SUM(oi.quantity * oi.unit_price)   AS revenue
FROM    order_item oi
JOIN    orders   o ON o.order_id    = oi.order_id
JOIN    variant  v ON v.variant_id  = oi.variant_id
JOIN    product  p ON p.product_id  = v.product_id
JOIN    category c ON c.category_id = p.category_id
LEFT JOIN category parent ON parent.category_id = c.parent_id
WHERE   o.status IN ('PAID', 'SHIPPED', 'DELIVERED')
GROUP BY COALESCE(parent.name, c.name)
ORDER BY revenue DESC;

-- Q6. Customers who never ordered  (LEFT JOIN + IS NULL, the "anti-join")
-- Keep every customer, attach orders if any, then keep rows where no order matched.
SELECT  u.user_id, u.full_name, u.email
FROM    app_user u
LEFT JOIN orders o ON o.user_id = u.user_id
WHERE   u.role = 'CUSTOMER'
  AND   o.order_id IS NULL;

-- Q7. FR6: items still returnable = delivered within the last 7 days and not already returned
SELECT  o.order_id, oi.order_item_id, p.name, o.delivered_at
FROM    orders o
JOIN    order_item oi ON oi.order_id   = o.order_id
JOIN    variant    v  ON v.variant_id  = oi.variant_id
JOIN    product    p  ON p.product_id  = v.product_id
LEFT JOIN return_request rr ON rr.order_item_id = oi.order_item_id
WHERE   o.status = 'DELIVERED'
  AND   o.delivered_at >= UTC_TIMESTAMP() - INTERVAL 7 DAY
  AND   rr.return_id IS NULL;
-- Seed dates are fixed, so this returns rows only close to the seed date (early Dec 2026).

-- Q8. FR2 filter by size, colour and price range, with EXPLAIN for Assessment 2
SELECT  p.name, v.size, v.colour, v.price
FROM    variant v
JOIN    product p ON p.product_id = v.product_id
WHERE   v.size = 'M' AND v.colour = 'Black'
  AND   v.price BETWEEN 500 AND 2000
  AND   p.is_active = TRUE
ORDER BY v.price
LIMIT 20;

EXPLAIN
SELECT  p.name, v.size, v.colour, v.price
FROM    variant v
JOIN    product p ON p.product_id = v.product_id
WHERE   v.size = 'M' AND v.colour = 'Black'
  AND   v.price BETWEEN 500 AND 2000;
-- Look at the "key" column: idx_variant_filter means the index is used.
-- With only 60 rows MySQL may still choose a full scan. That is normal and the optimizer's choice.
