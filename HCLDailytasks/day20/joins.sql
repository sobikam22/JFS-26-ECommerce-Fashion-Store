USE shop_db;

-- ============================================================
-- PART 0: Sanity checks (run these first)
-- Joins must not multiply rows: every check below should match.
-- ============================================================

SELECT 'categories'  AS table_name, COUNT(*) AS row_count FROM categories
UNION ALL SELECT 'suppliers',   COUNT(*) FROM suppliers
UNION ALL SELECT 'products',    COUNT(*) FROM products
UNION ALL SELECT 'customers',   COUNT(*) FROM customers
UNION ALL SELECT 'orders',      COUNT(*) FROM orders
UNION ALL SELECT 'order_items', COUNT(*) FROM order_items
UNION ALL SELECT 'employees',   COUNT(*) FROM employees;

-- Many-to-one joins keep the row count of the "many" side (expected 44 each).
SELECT COUNT(*) AS items_only          FROM order_items;
SELECT COUNT(*) AS items_join_orders   FROM order_items oi JOIN orders   o ON o.order_id   = oi.order_id;
SELECT COUNT(*) AS items_join_products FROM order_items oi JOIN products p ON p.product_id = oi.product_id;

-- Fan-out demo: after joining down to order_items, COUNT(*) counts item rows, not orders.
SELECT COUNT(*)                 AS rows_after_join,
       COUNT(DISTINCT o.order_id) AS real_order_count
FROM orders o
         JOIN order_items oi ON oi.order_id = o.order_id;

-- ============================================================
-- PART 1: 10 reporting questions
-- Revenue = quantity * unit_price, ignoring CANCELLED orders.
-- ============================================================

-- Q1. Customers who have never placed an order (LEFT JOIN + IS NULL).
SELECT c.customer_id, c.first_name, c.last_name, c.city
FROM customers c
         LEFT JOIN orders o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q2. Products that have never been ordered.
SELECT p.product_id, p.product_name, p.price
FROM products p
         LEFT JOIN order_items oi ON oi.product_id = p.product_id
WHERE oi.order_item_id IS NULL
ORDER BY p.product_id;

-- Q3. Revenue and units sold per category.
SELECT cat.category_name,
       SUM(oi.quantity)                 AS units_sold,
       SUM(oi.quantity * oi.unit_price) AS revenue
FROM order_items oi
         JOIN orders     o   ON o.order_id     = oi.order_id
         JOIN products   p   ON p.product_id   = oi.product_id
         JOIN categories cat ON cat.category_id = p.category_id
WHERE o.status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
ORDER BY revenue DESC;

-- Q4. Categories whose average order-line value is above 2500 (HAVING filters groups).
SELECT cat.category_name,
       COUNT(*)                                AS order_lines,
       ROUND(AVG(oi.quantity * oi.unit_price), 2) AS avg_line_value
FROM order_items oi
         JOIN orders     o   ON o.order_id     = oi.order_id
         JOIN products   p   ON p.product_id   = oi.product_id
         JOIN categories cat ON cat.category_id = p.category_id
WHERE o.status <> 'CANCELLED'
GROUP BY cat.category_id, cat.category_name
HAVING AVG(oi.quantity * oi.unit_price) > 2500
ORDER BY avg_line_value DESC;

-- Q5. Employee and manager pairs (self join).
SELECT e.emp_name AS employee, e.job_title, m.emp_name AS manager
FROM employees e
         JOIN employees m ON m.emp_id = e.manager_id
ORDER BY m.emp_id, e.emp_id;

-- Q5b. Same list, but keep the top manager who has nobody above them (LEFT JOIN).
SELECT e.emp_name AS employee, COALESCE(m.emp_name, '(no manager)') AS manager
FROM employees e
         LEFT JOIN employees m ON m.emp_id = e.manager_id
ORDER BY e.emp_id;

-- Q6. Full list of products and suppliers (FULL OUTER JOIN emulated with UNION).
-- Matched rows appear in both halves, so UNION (not UNION ALL) removes the duplicates.
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM products p
         LEFT JOIN suppliers s ON s.supplier_id = p.supplier_id
UNION
SELECT p.product_id, p.product_name, s.supplier_id, s.supplier_name
FROM products p
         RIGHT JOIN suppliers s ON s.supplier_id = p.supplier_id
ORDER BY 1, 3;

-- Q7. Orders and spend per customer, including customers with none.
-- COUNT(*) would report 1 for a customer with no orders; COUNT(o.order_id) correctly gives 0.
SELECT c.customer_id,
       c.first_name,
       COUNT(*)           AS wrong_count_star,
       COUNT(o.order_id)  AS order_count
FROM customers c
         LEFT JOIN orders o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.first_name
ORDER BY order_count DESC, c.customer_id;

-- Q8. Cities with more than 2 non-cancelled orders.
-- WHERE removes cancelled rows BEFORE grouping; HAVING filters the finished groups.
SELECT c.city, COUNT(o.order_id) AS order_count
FROM customers c
         JOIN orders o ON o.customer_id = c.customer_id
WHERE o.status <> 'CANCELLED'
GROUP BY c.city
HAVING COUNT(o.order_id) > 2
ORDER BY order_count DESC, c.city;

-- Q9. Units and revenue per supplier; products with no supplier show as 'Unassigned'.
SELECT COALESCE(s.supplier_name, 'Unassigned') AS supplier,
       SUM(oi.quantity)                          AS units_sold,
       SUM(oi.quantity * oi.unit_price)          AS revenue
FROM order_items oi
         JOIN orders   o ON o.order_id   = oi.order_id
         JOIN products p ON p.product_id = oi.product_id
         LEFT JOIN suppliers s ON s.supplier_id = p.supplier_id
WHERE o.status <> 'CANCELLED'
GROUP BY s.supplier_id, s.supplier_name
ORDER BY revenue DESC;

-- Q10. Average order value per city, with no duplicate rows from the join.
-- Totals are first built ONE ROW PER ORDER in a derived table, then averaged.
SELECT c.city,
       COUNT(*)                         AS orders_counted,
       ROUND(AVG(ot.order_total), 2)    AS avg_order_value
FROM (
         SELECT o.order_id, o.customer_id, SUM(oi.quantity * oi.unit_price) AS order_total
         FROM orders o
                  JOIN order_items oi ON oi.order_id = o.order_id
         WHERE o.status <> 'CANCELLED'
         GROUP BY o.order_id, o.customer_id
     ) ot
         JOIN customers c ON c.customer_id = ot.customer_id
GROUP BY c.city
ORDER BY avg_order_value DESC;

-- ============================================================
-- PART 2: Reconciliation (the category totals must equal the grand total)
-- ============================================================

SELECT SUM(oi.quantity * oi.unit_price) AS grand_total_revenue
FROM order_items oi
         JOIN orders o ON o.order_id = oi.order_id
WHERE o.status <> 'CANCELLED';