-- V2: indexes (same names as the @Index annotations in the entities)
CREATE INDEX idx_variant_filter        ON variant (size, colour, price);        -- product search filters
CREATE INDEX idx_orders_customer_date  ON orders  (customer_email, order_date); -- "my orders", newest first
