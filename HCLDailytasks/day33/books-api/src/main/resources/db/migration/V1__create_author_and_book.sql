-- V1: base schema. Never edit this file after it has run: add V4, V5... for changes.
CREATE TABLE author (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_author_email UNIQUE (email)
) ENGINE = InnoDB;

CREATE TABLE book (
    id        BIGINT         NOT NULL AUTO_INCREMENT,
    title     VARCHAR(200)   NOT NULL,
    isbn      VARCHAR(20)    NOT NULL,
    price     DECIMAL(10, 2) NOT NULL,
    pages     INT            NOT NULL,
    author_id BIGINT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_book_isbn UNIQUE (isbn),
    CONSTRAINT fk_book_author FOREIGN KEY (author_id) REFERENCES author (id),
    CONSTRAINT chk_book_price CHECK (price > 0),
    CONSTRAINT chk_book_pages CHECK (pages > 0)
) ENGINE = InnoDB;
