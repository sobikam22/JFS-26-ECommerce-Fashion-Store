package com.hcl.books.entity;

import com.hcl.books.exception.BookUnavailableException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 20)
    private String isbn;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer pages;

    @Column(name = "available_copies", nullable = false)
    private int availableCopies = 3;

    // OPTIMISTIC LOCKING: Hibernate adds "AND version = ?" to every UPDATE and increases the number.
    // If another transaction changed the row first, 0 rows match and Hibernate throws
    // ObjectOptimisticLockingFailureException (our handler returns 409).
    @Version
    private Long version;

    // OWNING side of the many-to-one: this class holds the foreign key column author_id.
    // LAZY: the author is loaded only when we really use it (this is where N+1 comes from).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    // MANY-TO-MANY: Book owns the relationship and the join table book_tag(book_id, tag_id).
    // @BatchSize loads the tags of up to 50 books with ONE query instead of one query per book.
    @ManyToMany
    @JoinTable(name = "book_tag",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id"))
    @BatchSize(size = 50)
    private Set<Tag> tags = new LinkedHashSet<>();

    protected Book() { }

    public Book(String title, String isbn, BigDecimal price, Integer pages, Author author) {
        this.title = title;
        this.isbn = isbn;
        this.price = price;
        this.pages = pages;
        this.author = author;
    }

    // The business rule lives with the data it protects (same idea as Variant.reduceStock in the Fashion Store).
    public void borrowCopy() {
        if (availableCopies <= 0) {
            throw new BookUnavailableException("No copies of '" + title + "' are available");
        }
        availableCopies--;
    }

    public void returnCopy() {
        availableCopies++;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getPages() { return pages; }
    public void setPages(Integer pages) { this.pages = pages; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }
    public Long getVersion() { return version; }
    public Author getAuthor() { return author; }
    public Set<Tag> getTags() { return tags; }
}
