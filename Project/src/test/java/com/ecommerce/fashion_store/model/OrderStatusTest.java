package com.ecommerce.fashion_store.model;

import com.ecommerce.fashion_store.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderStatusTest {

    @Test
    void normalForwardFlow_isAllowed() {
        assertThat(OrderStatus.PLACED.canMoveTo(OrderStatus.PAID)).isTrue();
        assertThat(OrderStatus.PAID.canMoveTo(OrderStatus.SHIPPED)).isTrue();
        assertThat(OrderStatus.SHIPPED.canMoveTo(OrderStatus.DELIVERED)).isTrue();
    }

    @Test
    void cancelling_isAllowedOnlyBeforeShipping() {
        assertThat(OrderStatus.PLACED.canMoveTo(OrderStatus.CANCELLED)).isTrue();
        assertThat(OrderStatus.PAID.canMoveTo(OrderStatus.CANCELLED)).isTrue();
        assertThat(OrderStatus.SHIPPED.canMoveTo(OrderStatus.CANCELLED)).isFalse();
        assertThat(OrderStatus.DELIVERED.canMoveTo(OrderStatus.CANCELLED)).isFalse();
    }

    @Test
    void skippingOrGoingBackwards_isNotAllowed() {
        assertThat(OrderStatus.PAID.canMoveTo(OrderStatus.DELIVERED)).isFalse();
        assertThat(OrderStatus.DELIVERED.canMoveTo(OrderStatus.SHIPPED)).isFalse();
        assertThat(OrderStatus.SHIPPED.canMoveTo(OrderStatus.PAID)).isFalse();
    }

    @Test
    void finishedOrders_cannotMoveAnywhere() {
        for (OrderStatus next : OrderStatus.values()) {
            assertThat(OrderStatus.DELIVERED.canMoveTo(next)).isFalse();
            assertThat(OrderStatus.CANCELLED.canMoveTo(next)).isFalse();
        }
    }

    @Test
    void from_ignoresCaseAndSpaces() {
        assertThat(OrderStatus.from("shipped")).isEqualTo(OrderStatus.SHIPPED);
        assertThat(OrderStatus.from("  Delivered ")).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void from_rejectsUnknownOrMissing() {
        assertThatThrownBy(() -> OrderStatus.from("teleported"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("teleported");
        assertThatThrownBy(() -> OrderStatus.from(null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> OrderStatus.from(" ")).isInstanceOf(BadRequestException.class);
    }
}
