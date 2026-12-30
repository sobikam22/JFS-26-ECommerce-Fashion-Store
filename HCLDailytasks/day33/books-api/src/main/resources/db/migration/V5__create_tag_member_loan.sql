-- V5: many-to-many (book <-> tag) and the borrowing tables.
CREATE TABLE tag (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_tag_name UNIQUE (name)
) ENGINE = InnoDB;

CREATE TABLE book_tag (                                   -- join table: owned by Book.tags
    book_id BIGINT NOT NULL,
    tag_id  BIGINT NOT NULL,
    PRIMARY KEY (book_id, tag_id),
    CONSTRAINT fk_book_tag_book FOREIGN KEY (book_id) REFERENCES book (id) ON DELETE CASCADE,
    CONSTRAINT fk_book_tag_tag  FOREIGN KEY (tag_id)  REFERENCES tag (id)  ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE member (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_member_email UNIQUE (email)
) ENGINE = InnoDB;

CREATE TABLE loan (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    member_id   BIGINT      NOT NULL,
    book_id     BIGINT      NOT NULL,
    borrowed_at DATETIME(6) NOT NULL,                     -- UTC
    due_date    DATE        NOT NULL,
    returned_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_loan_member FOREIGN KEY (member_id) REFERENCES member (id),
    CONSTRAINT fk_loan_book   FOREIGN KEY (book_id)   REFERENCES book (id),
    INDEX idx_loan_member_active (member_id, returned_at)  -- "active loans of a member"
) ENGINE = InnoDB;
