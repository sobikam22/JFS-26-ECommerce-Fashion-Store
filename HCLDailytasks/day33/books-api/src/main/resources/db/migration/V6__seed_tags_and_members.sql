-- V6: sample tags, tag assignments and members.
INSERT INTO tag (name) VALUES ('java'), ('classic'), ('craftsmanship');

INSERT INTO book_tag (book_id, tag_id)
SELECT b.id, t.id FROM book b JOIN tag t ON t.name = 'java'
WHERE b.isbn IN ('9780134685991', '9780321349606');

INSERT INTO book_tag (book_id, tag_id)
SELECT b.id, t.id FROM book b JOIN tag t ON t.name = 'craftsmanship'
WHERE b.isbn = '9780132350884';

INSERT INTO member (name, email) VALUES
    ('Asha Kumar',   'asha@example.com'),
    ('Ravi Shankar', 'ravi@example.com'),
    ('Test Blocked', 'blocked@blocked.test');   -- its receipt always fails: use it to demo the rollback
