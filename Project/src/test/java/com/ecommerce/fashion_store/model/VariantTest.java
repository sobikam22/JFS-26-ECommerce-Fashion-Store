package com.ecommerce.fashion_store.model;

import com.ecommerce.fashion_store.exception.InsufficientStockException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VariantTest {

    private Variant variant(int stock) {
        return new Variant(new Product(), "SH-001-M-BLU", "M", "Blue", new BigDecimal("1099.00"), stock);
    }

    @Test
    void reduceStock_subtractsQuantity() {
        Variant v = variant(10);

        v.reduceStock(3);

        assertThat(v.getStockQty()).isEqualTo(7);
    }

    @Test
    void reduceStock_canTakeTheLastItem() {
        Variant v = variant(2);

        v.reduceStock(2);

        assertThat(v.getStockQty()).isZero();
    }

    @Test
    void reduceStock_whenNotEnough_throws_andStockUnchanged() {
        Variant v = variant(2);

        assertThatThrownBy(() -> v.reduceStock(5))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("SH-001-M-BLU");

        assertThat(v.getStockQty()).isEqualTo(2);
    }

    @Test
    void reduceStock_withZeroOrNegative_throws() {
        Variant v = variant(5);

        assertThatThrownBy(() -> v.reduceStock(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> v.reduceStock(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(v.getStockQty()).isEqualTo(5);
    }

    @Test
    void increaseStock_addsQuantity() {
        Variant v = variant(5);

        v.increaseStock(4);

        assertThat(v.getStockQty()).isEqualTo(9);
    }

    @Test
    void replaceStock_setsTheExactQuantity() {
        Variant v = variant(5);

        v.replaceStock(40);
        v.replaceStock(40);   // same request twice: same result (idempotent)

        assertThat(v.getStockQty()).isEqualTo(40);
    }

    @Test
    void replaceStock_canSetZero_butNotNegative() {
        Variant v = variant(5);

        v.replaceStock(0);
        assertThat(v.getStockQty()).isZero();

        assertThatThrownBy(() -> v.replaceStock(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(v.getStockQty()).isZero();
    }
}
