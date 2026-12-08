DROP DATABASE IF EXISTS shop_db;
CREATE DATABASE shop_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE shop_db;

CREATE TABLE categories (
                            category_id    INT          NOT NULL AUTO_INCREMENT,
                            category_name  VARCHAR(50)  NOT NULL,
                            CONSTRAINT pk_categories PRIMARY KEY (category_id),
                            CONSTRAINT uq_category_name UNIQUE (category_name)
) ENGINE = InnoDB;

CREATE TABLE suppliers (
                           supplier_id    INT          NOT NULL AUTO_INCREMENT,
                           supplier_name  VARCHAR(80)  NOT NULL,
                           city           VARCHAR(50)  NOT NULL,
                           CONSTRAINT pk_suppliers PRIMARY KEY (supplier_id),
                           CONSTRAINT uq_supplier_name UNIQUE (supplier_name)
) ENGINE = InnoDB;

CREATE TABLE products (
                          product_id    INT            NOT NULL AUTO_INCREMENT,
                          product_name  VARCHAR(80)    NOT NULL,
                          category_id   INT            NOT NULL,
                          supplier_id   INT            NULL,
                          price         DECIMAL(10,2)  NOT NULL,
                          stock_qty     INT            NOT NULL DEFAULT 0,
                          CONSTRAINT pk_products PRIMARY KEY (product_id),
                          CONSTRAINT chk_product_price CHECK (price > 0),
                          CONSTRAINT fk_prod_category FOREIGN KEY (category_id) REFERENCES categories (category_id),
                          CONSTRAINT fk_prod_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)
) ENGINE = InnoDB;

CREATE TABLE customers (
                           customer_id  INT           NOT NULL AUTO_INCREMENT,
                           first_name   VARCHAR(50)   NOT NULL,
                           last_name    VARCHAR(50)   NOT NULL,
                           email        VARCHAR(100)  NOT NULL,
                           city         VARCHAR(50)   NOT NULL,
                           joined_date  DATE          NOT NULL,
                           CONSTRAINT pk_customers PRIMARY KEY (customer_id),
                           CONSTRAINT uq_customer_email UNIQUE (email)
) ENGINE = InnoDB;

CREATE TABLE orders (
                        order_id     INT          NOT NULL AUTO_INCREMENT,
                        customer_id  INT          NOT NULL,
                        order_date   DATE         NOT NULL,
                        status       VARCHAR(15)  NOT NULL,
                        CONSTRAINT pk_orders PRIMARY KEY (order_id),
                        CONSTRAINT chk_order_status CHECK (status IN ('PENDING', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
                        CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
) ENGINE = InnoDB;

CREATE TABLE order_items (
                             order_item_id  INT            NOT NULL AUTO_INCREMENT,
                             order_id       INT            NOT NULL,
                             product_id     INT            NOT NULL,
                             quantity       INT            NOT NULL,
                             unit_price     DECIMAL(10,2)  NOT NULL,
                             CONSTRAINT pk_order_items PRIMARY KEY (order_item_id),
                             CONSTRAINT uq_order_product UNIQUE (order_id, product_id),
                             CONSTRAINT chk_item_qty CHECK (quantity > 0),
                             CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
                             CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES products (product_id)
) ENGINE = InnoDB;

CREATE TABLE employees (
                           emp_id      INT          NOT NULL AUTO_INCREMENT,
                           emp_name    VARCHAR(80)  NOT NULL,
                           job_title   VARCHAR(60)  NOT NULL,
                           manager_id  INT          NULL,
                           CONSTRAINT pk_employees PRIMARY KEY (emp_id),
                           CONSTRAINT fk_emp_manager FOREIGN KEY (manager_id) REFERENCES employees (emp_id)
) ENGINE = InnoDB;

INSERT INTO categories (category_id, category_name) VALUES
                                                        (1, 'Men'),
                                                        (2, 'Women'),
                                                        (3, 'Kids'),
                                                        (4, 'Footwear'),
                                                        (5, 'Accessories'),
                                                        (6, 'Home & Lifestyle');

INSERT INTO suppliers (supplier_id, supplier_name, city) VALUES
                                                             (1, 'Madras Cotton Mills', 'Tiruppur'),
                                                             (2, 'Royal Weaves', 'Jaipur'),
                                                             (3, 'StepUp Footwear', 'Agra'),
                                                             (4, 'Little Stars Apparel', 'Ludhiana'),
                                                             (5, 'Glam Accessories', 'Mumbai'),
                                                             (6, 'Urban Threads', 'Bengaluru');

INSERT INTO products (product_id, product_name, category_id, supplier_id, price, stock_qty) VALUES
                                                                                                (1, 'Men''s Cotton T-Shirt', 1, 1, 599, 120),
                                                                                                (2, 'Men''s Slim Fit Jeans', 1, 1, 1499, 80),
                                                                                                (3, 'Men''s Formal Shirt', 1, 2, 1299, 60),
                                                                                                (4, 'Men''s Hoodie', 1, 1, 1799, 45),
                                                                                                (5, 'Women''s Kurti', 2, 2, 999, 100),
                                                                                                (6, 'Women''s Summer Dress', 2, 2, 1599, 70),
                                                                                                (7, 'Women''s Denim Jacket', 2, 1, 2199, 35),
                                                                                                (8, 'Women''s Leggings', 2, NULL, 499, 150),
                                                                                                (9, 'Kids T-Shirt Pack', 3, 4, 699, 90),
                                                                                                (10, 'Kids Denim Shorts', 3, 4, 549, 12),
                                                                                                (11, 'Kids Party Frock', 3, 4, 1199, 40),
                                                                                                (12, 'Men''s Running Shoes', 4, 3, 2499, 55),
                                                                                                (13, 'Women''s Sandals', 4, 3, 1099, 75),
                                                                                                (14, 'Kids School Shoes', 4, 3, 899, 65),
                                                                                                (15, 'Unisex Sports Sneakers', 4, NULL, 2999, 30),
                                                                                                (16, 'Leather Belt', 5, 5, 799, 85),
                                                                                                (17, 'Sunglasses', 5, 5, 1299, 50),
                                                                                                (18, 'Handbag', 5, 5, 1899, 40),
                                                                                                (19, 'Wrist Watch', 5, 5, 2499, 8),
                                                                                                (20, 'Silk Scarf', 5, 2, 649, 60);

INSERT INTO customers (customer_id, first_name, last_name, email, city, joined_date) VALUES
                                                                                         (1, 'Arun', 'Kumar', 'arun.kumar@mail.com', 'Chennai', '2025-01-12'),
                                                                                         (2, 'Bhavana', 'Nair', 'bhavana.nair@mail.com', 'Bengaluru', '2025-02-03'),
                                                                                         (3, 'Charan', 'Reddy', 'charan.reddy@mail.com', 'Hyderabad', '2025-02-20'),
                                                                                         (4, 'Divya', 'Menon', 'divya.menon@mail.com', 'Chennai', '2025-03-15'),
                                                                                         (5, 'Eshwar', 'Iyer', 'eshwar.iyer@mail.com', 'Coimbatore', '2025-04-01'),
                                                                                         (6, 'Farah', 'Khan', 'farah.khan@mail.com', 'Mumbai', '2025-04-18'),
                                                                                         (7, 'Gokul', 'Raj', 'gokul.raj@mail.com', 'Chennai', '2025-05-09'),
                                                                                         (8, 'Hema', 'Lakshmi', 'hema.lakshmi@mail.com', 'Bengaluru', '2025-06-22'),
                                                                                         (9, 'Ishaan', 'Verma', 'ishaan.verma@mail.com', 'Delhi', '2025-07-30'),
                                                                                         (10, 'Janani', 'Subramanian', 'janani.subramanian@mail.com', 'Coimbatore', '2025-08-14'),
                                                                                         (11, 'Karthik', 'Pillai', 'karthik.pillai@mail.com', 'Mumbai', '2025-09-05'),
                                                                                         (12, 'Lakshmi', 'Narayanan', 'lakshmi.narayanan@mail.com', 'Hyderabad', '2025-10-11'),
                                                                                         (13, 'Manoj', 'Gupta', 'manoj.gupta@mail.com', 'Delhi', '2025-11-02'),
                                                                                         (14, 'Nisha', 'Sharma', 'nisha.sharma@mail.com', 'Chennai', '2025-11-25'),
                                                                                         (15, 'Omar', 'Sheikh', 'omar.sheikh@mail.com', 'Bengaluru', '2025-12-08');

INSERT INTO orders (order_id, customer_id, order_date, status) VALUES
                                                                   (1, 1, '2026-01-08', 'SHIPPED'),
                                                                   (2, 2, '2026-01-15', 'CANCELLED'),
                                                                   (3, 3, '2026-01-22', 'SHIPPED'),
                                                                   (4, 4, '2026-02-02', 'PENDING'),
                                                                   (5, 5, '2026-02-09', 'DELIVERED'),
                                                                   (6, 6, '2026-03-16', 'PENDING'),
                                                                   (7, 7, '2026-03-23', 'DELIVERED'),
                                                                   (8, 8, '2026-03-03', 'SHIPPED'),
                                                                   (9, 9, '2026-04-10', 'DELIVERED'),
                                                                   (10, 10, '2026-04-17', 'DELIVERED'),
                                                                   (11, 11, '2026-05-24', 'SHIPPED'),
                                                                   (12, 12, '2026-05-04', 'DELIVERED'),
                                                                   (13, 7, '2026-05-11', 'SHIPPED'),
                                                                   (14, 7, '2026-06-18', 'DELIVERED'),
                                                                   (15, 2, '2026-06-25', 'DELIVERED'),
                                                                   (16, 2, '2026-07-05', 'DELIVERED'),
                                                                   (17, 9, '2026-07-12', 'DELIVERED'),
                                                                   (18, 1, '2026-07-19', 'DELIVERED'),
                                                                   (19, 12, '2026-08-26', 'DELIVERED'),
                                                                   (20, 6, '2026-08-06', 'DELIVERED'),
                                                                   (21, 4, '2026-09-13', 'CANCELLED'),
                                                                   (22, 9, '2026-09-20', 'DELIVERED'),
                                                                   (23, 3, '2026-09-27', 'DELIVERED'),
                                                                   (24, 4, '2026-10-07', 'CANCELLED'),
                                                                   (25, 4, '2026-10-14', 'PENDING');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price) VALUES
                                                                                        (1, 1, 1, 3, 599),
                                                                                        (2, 2, 2, 1, 1499),
                                                                                        (3, 2, 17, 1, 1299),
                                                                                        (4, 3, 3, 1, 1299),
                                                                                        (5, 3, 8, 1, 499),
                                                                                        (6, 4, 4, 1, 1799),
                                                                                        (7, 5, 5, 3, 999),
                                                                                        (8, 5, 11, 2, 1199),
                                                                                        (9, 6, 6, 3, 1599),
                                                                                        (10, 7, 7, 1, 2199),
                                                                                        (11, 8, 8, 3, 499),
                                                                                        (12, 9, 9, 1, 699),
                                                                                        (13, 10, 11, 3, 1199),
                                                                                        (14, 11, 11, 1, 1199),
                                                                                        (15, 11, 12, 3, 2499),
                                                                                        (16, 12, 12, 3, 2499),
                                                                                        (17, 12, 13, 2, 1099),
                                                                                        (18, 12, 16, 3, 799),
                                                                                        (19, 13, 14, 1, 899),
                                                                                        (20, 14, 4, 2, 1799),
                                                                                        (21, 14, 5, 2, 999),
                                                                                        (22, 14, 15, 1, 2999),
                                                                                        (23, 15, 2, 1, 1499),
                                                                                        (24, 15, 7, 1, 2199),
                                                                                        (25, 15, 16, 1, 799),
                                                                                        (26, 16, 1, 3, 599),
                                                                                        (27, 16, 12, 2, 2499),
                                                                                        (28, 16, 17, 2, 1299),
                                                                                        (29, 17, 2, 2, 1499),
                                                                                        (30, 17, 6, 3, 1599),
                                                                                        (31, 17, 18, 2, 1899),
                                                                                        (32, 18, 20, 3, 649),
                                                                                        (33, 19, 1, 1, 599),
                                                                                        (34, 20, 2, 1, 1499),
                                                                                        (35, 20, 3, 1, 1299),
                                                                                        (36, 20, 11, 1, 1199),
                                                                                        (37, 21, 1, 1, 599),
                                                                                        (38, 21, 3, 3, 1299),
                                                                                        (39, 21, 18, 3, 1899),
                                                                                        (40, 22, 4, 2, 1799),
                                                                                        (41, 23, 5, 2, 999),
                                                                                        (42, 23, 9, 1, 699),
                                                                                        (43, 24, 6, 1, 1599),
                                                                                        (44, 25, 7, 2, 2199);

INSERT INTO employees (emp_id, emp_name, job_title, manager_id) VALUES
                                                                    (1, 'Rajesh Kumar', 'Managing Director', NULL),
                                                                    (2, 'Sunita Rao', 'Head of Sales', 1),
                                                                    (3, 'Arvind Nair', 'Head of Operations', 1),
                                                                    (4, 'Kavya Menon', 'Sales Lead', 2),
                                                                    (5, 'Imran Sheikh', 'Sales Executive', 4),
                                                                    (6, 'Divya Pillai', 'Sales Executive', 4),
                                                                    (7, 'Harish Babu', 'Warehouse Supervisor', 3),
                                                                    (8, 'Lakshmi Iyer', 'Warehouse Associate', 7);