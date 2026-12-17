package com.ecommerce.fashion_store.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Entity
// Index for "my orders": find a customer's orders, newest first.
@Table(name = "orders",
        indexes = @Index(name = "idx_orders_customer_date", columnList = "customer_email, order_date"))
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private String shippingAddress;

    @Column(nullable = false, length = 20)
    private String shippingMethod;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal shippingFee;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    // PLACED, PAID, SHIPPED, DELIVERED, CANCELLED ...
    @Column(nullable = false)
    private String status;

    // Reference returned by the payment gateway, for example CARD-1A2B3C4D.
    @Column(length = 60)
    private String paymentReference;

    @Column(nullable = false)
    private LocalDateTime orderDate;

    // Set when the order is delivered. The 7-day return window starts here (returns come later).
    private LocalDateTime deliveredAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();

    public Order() {
        this.orderDate = LocalDateTime.now(ZoneOffset.UTC);
        this.status = "PENDING";
        this.shippingMethod = "STANDARD";
        this.shippingFee = BigDecimal.ZERO;
        this.totalAmount = BigDecimal.ZERO;
    }

    // Keeps both sides of the relationship in sync.
    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    // ---------------------------------------------------------------
    // BUILDER pattern: build a complex object step by step, and check it is complete at the end.
    // ---------------------------------------------------------------
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {

        private record PendingItem(Variant variant, int quantity, BigDecimal unitPrice) {
        }

        private String customerEmail;
        private String shippingAddress;
        private String shippingMethod = "STANDARD";
        private BigDecimal shippingFee = BigDecimal.ZERO;
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private String status = "PLACED";
        private String paymentReference;
        private final List<PendingItem> items = new ArrayList<>();

        public Builder customerEmail(String customerEmail) { this.customerEmail = customerEmail; return this; }
        public Builder shippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; return this; }
        public Builder shipping(String method, BigDecimal fee) { this.shippingMethod = method; this.shippingFee = fee; return this; }
        public Builder totalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder paymentReference(String paymentReference) { this.paymentReference = paymentReference; return this; }

        public Builder addItem(Variant variant, int quantity, BigDecimal unitPrice) {
            items.add(new PendingItem(variant, quantity, unitPrice));
            return this;
        }

        public Order build() {
            if (customerEmail == null || customerEmail.isBlank()) {
                throw new IllegalStateException("An order needs a customer email");
            }
            if (shippingAddress == null || shippingAddress.isBlank()) {
                throw new IllegalStateException("An order needs a shipping address");
            }
            if (items.isEmpty()) {
                throw new IllegalStateException("An order needs at least one item");
            }

            Order order = new Order();
            order.customerEmail = customerEmail;
            order.shippingAddress = shippingAddress;
            order.shippingMethod = shippingMethod;
            order.shippingFee = shippingFee;
            order.totalAmount = totalAmount;
            order.status = status;
            order.paymentReference = paymentReference;
            for (PendingItem item : items) {
                order.addOrderItem(new OrderItem(order, item.variant(), item.quantity(), item.unitPrice()));
            }
            return order;
        }
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getShippingMethod() { return shippingMethod; }
    public void setShippingMethod(String shippingMethod) { this.shippingMethod = shippingMethod; }

    public BigDecimal getShippingFee() { return shippingFee; }
    public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }

    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }
}
