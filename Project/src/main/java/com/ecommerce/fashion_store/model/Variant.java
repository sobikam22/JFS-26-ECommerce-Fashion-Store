package com.ecommerce.fashion_store.model;

import com.ecommerce.fashion_store.exception.InsufficientStockException;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
// Index for the customer filter: size + colour + price (the search query in ProductRepository).
@Table(name = "variant",
        indexes = @Index(name = "idx_variant_filter", columnList = "size, colour, price"))
public class Variant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "variant_id")
    private Long id;

    // Many variants belong to one product (a Denim Jacket in M/Blue, L/Black, ...).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 10)
    private String size;

    @Column(nullable = false, length = 30)
    private String colour;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_qty", nullable = false)
    private int stockQty;

    // Optimistic locking: if two customers update the same row at once, the second one fails
    // instead of silently overwriting the first.
    @Version
    private Long version;

    public Variant() {}

    public Variant(Product product, String sku, String size, String colour, BigDecimal price, int stockQty) {
        this.product = product;
        this.sku = sku;
        this.size = size;
        this.colour = colour;
        this.price = price;
        this.stockQty = stockQty;
    }

    // Business rule lives with the data it protects (encapsulation).
    public void reduceStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (quantity > stockQty) {
            throw new InsufficientStockException("Insufficient stock for SKU " + sku
                    + " (Available: " + stockQty + ", Requested: " + quantity + ")");
        }
        stockQty -= quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        stockQty += quantity;
    }

    // Admin stock count (set the shelf quantity). Sales use reduceStock() instead.
    // Setting an absolute value is idempotent: sending the same request twice gives the same result.
    public void replaceStock(int newQuantity) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.stockQty = newQuantity;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getColour() { return colour; }
    public void setColour(String colour) { this.colour = colour; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getStockQty() { return stockQty; }

    public Long getVersion() { return version; }
}
