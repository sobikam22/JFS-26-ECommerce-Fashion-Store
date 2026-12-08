USE shop_db;

-- ============================================================
-- Five business reports for the fashion store
-- Revenue = quantity * unit_price, ignoring CANCELLED orders.
-- ============================================================

-- Report 1: Monthly sales summary (orders, units, revenue, average order value).
SELECT DATE_FORMAT(o.order_date, '%Y-%m')                              AS sales_month,
       COUNT(DISTINCT o.order_id)                                      AS orders,
       SUM(oi.quantity)                                                AS units_sold,
       SUM(oi.quantity * oi.unit_price)                                AS revenue,
       ROUND(SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id), 2) AS avg_order_value
FROM orders o
         JOIN order_items oi ON oi.order_id = o.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY DATE_FORMAT(o.order_date, '%Y-%m')
HAVING SUM(oi.quantity * oi.unit_price) >= 3000
ORDER BY sales_month;

-- Report 2: Top 5 best-selling products (at least 3 units sold).
SELECT p.product_id,
       p.product_name,
       cat.category_name,
       SUM(oi.quantity)                 AS units_sold,
       SUM(oi.quantity * oi.unit_price) AS revenue
FROM order_items oi
         JOIN orders     o   ON o.order_id      = oi.order_id
         JOIN products   p   ON p.product_id    = oi.product_id
         JOIN categories cat ON cat.category_id = p.category_id
WHERE o.status <> 'CANCELLED'
GROUP BY p.product_id, p.product_name, cat.category_name
HAVING SUM(oi.quantity) >= 3
ORDER BY units_sold DESC, revenue DESC, p.product_id
LIMIT 5;

-- Report 3: Customer value segments (customers spending 5000 or more).
SELECT c.customer_id,
       CONCAT(c.first_name, ' ', c.last_name) AS customer,
       c.city,
       COUNT(DISTINCT o.order_id)             AS orders,
       SUM(oi.quantity * oi.unit_price)       AS total_spent,
       CASE
           WHEN SUM(oi.quantity * oi.unit_price) >= 10000 THEN 'Gold'
           ELSE 'Silver'
           END                                    AS segment
FROM customers c
         JOIN orders o       ON o.customer_id = c.customer_id
         JOIN order_items oi ON oi.order_id   = o.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY c.customer_id, c.first_name, c.last_name, c.city
HAVING SUM(oi.quantity * oi.unit_price) >= 5000
ORDER BY total_spent DESC;

-- Report 4: Inventory value by supplier (products without a supplier appear as 'Unassigned').
SELECT COALESCE(s.supplier_name, 'Unassigned') AS supplier,
       COUNT(p.product_id)                     AS products,
       SUM(p.stock_qty)                        AS units_in_stock,
       SUM(p.price * p.stock_qty)              AS stock_value
FROM products p
         LEFT JOIN suppliers s ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name
HAVING SUM(p.price * p.stock_qty) > 50000
ORDER BY stock_value DESC;

-- Report 5: Cancellation rate by customer city (cities with at least one cancellation).
SELECT c.city,
       COUNT(o.order_id)                                       AS total_orders,
       SUM(o.status = 'CANCELLED')                             AS cancelled_orders,
       ROUND(100 * SUM(o.status = 'CANCELLED') / COUNT(o.order_id), 1) AS cancel_rate_pct
FROM customers c
         JOIN orders o ON o.customer_id = c.customer_id
GROUP BY c.city
HAVING SUM(o.status = 'CANCELLED') >= 1
ORDER BY cancel_rate_pct DESC, c.city;