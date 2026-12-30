-- V4: copies that can be borrowed + the @Version column for optimistic locking.
ALTER TABLE book ADD COLUMN available_copies INT    NOT NULL DEFAULT 3;
ALTER TABLE book ADD COLUMN version          BIGINT NOT NULL DEFAULT 0;
-- DB safety net: even if application code is wrong, copies can never go below zero.
ALTER TABLE book ADD CONSTRAINT chk_book_copies CHECK (available_copies >= 0);
