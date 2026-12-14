package com.ecommerce.fashion_store.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderBuilderTest {

    private Variant variant() {
        return new Variant(new Product("Shirt", "Cotton", new Category("Shirts", null)),
                "SH-M", "M", "Blue", new BigDecimal("1000.00"), 10);
    }

    @Test
    void build_createsCompleteOrder_withItemsLinkedBack() {
        Order order = Order.builder()
                .customerEmail("asha@example.com")
                .shippingAddress("12 Gandhi Road")
                .shipping("EXPRESS", new BigDecimal("199.00"))
                .totalAmount(new BigDecimal("2199.00"))
                .paymentReference("CARD-1")
                .status("PAID")
                .addItem(variant(), 2, new BigDecimal("1000.00"))
                .build();

        assertThat(order.getCustomerEmail()).isEqualTo("asha@example.com");
        assertThat(order.getShippingMethod()).isEqualTo("EXPRESS");
        assertThat(order.getShippingFee()).isEqualByComparingTo("199.00");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("2199.00");
        assertThat(order.getStatus()).isEqualTo("PAID");
        assertThat(order.getOrderItems()).hasSize(1);
        assertThat(order.getOrderItems().get(0).getOrder()).isSameAs(order);
        assertThat(order.getOrderItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void build_usesSensibleDefaults() {
        Order order = Order.builder()
                .customerEmail("a@b.com").shippingAddress("x")
                .addItem(variant(), 1, new BigDecimal("1000.00"))
                .build();

        assertThat(order.getStatus()).isEqualTo("PLACED");
        assertThat(order.getShippingMethod()).isEqualTo("STANDARD");
        assertThat(order.getShippingFee()).isEqualByComparingTo("0");
    }

    @Test
    void build_withoutEmail_fails() {
        assertThatThrownBy(() -> Order.builder().shippingAddress("x")
                .addItem(variant(), 1, BigDecimal.TEN).build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("email");
    }

    @Test
    void build_withoutItems_fails() {
        assertThatThrownBy(() -> Order.builder().customerEmail("a@b.com").shippingAddress("x").build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("item");
    }
}
