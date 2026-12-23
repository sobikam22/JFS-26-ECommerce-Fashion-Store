-- V3: sample rows so the API has data on the first start (this replaces the Day 29 DataLoader class).
INSERT INTO author (name, email) VALUES
    ('Joshua Bloch',     'joshua@example.com'),
    ('Robert C. Martin', 'robert@example.com');

INSERT INTO book (title, isbn, price, pages, author_id) VALUES
    ('Effective Java',               '9780134685991',  899.00, 416, (SELECT id FROM author WHERE email = 'joshua@example.com')),
    ('Java Concurrency in Practice', '9780321349606', 1099.00, 384, (SELECT id FROM author WHERE email = 'joshua@example.com')),
    ('Clean Code',                   '9780132350884',  999.00, 464, (SELECT id FROM author WHERE email = 'robert@example.com'));
