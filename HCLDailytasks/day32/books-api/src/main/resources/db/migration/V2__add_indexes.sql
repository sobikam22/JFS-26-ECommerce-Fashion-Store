-- V2: indexes for the queries in BookRepository.
-- (MySQL already indexes the foreign key author_id and the unique columns email and isbn.)
CREATE INDEX idx_book_price ON book (price);   -- findByPriceBetween, findAffordableByAuthor
CREATE INDEX idx_book_title ON book (title);   -- title lookups and sorting
