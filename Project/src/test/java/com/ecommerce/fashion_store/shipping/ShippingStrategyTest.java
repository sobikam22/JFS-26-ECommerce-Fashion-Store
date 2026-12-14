package com.ecommerce.fashion_store.shipping;

import com.ecommerce.fashion_store.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShippingStrategyTest {

    private final ShippingStrategyFactory factory =
            new ShippingStrategyFactory(List.of(new StandardShipping(), new ExpressShipping()));

    @Test
    void standard_chargesFlatFee_belowThreshold() {
        assertThat(new StandardShipping().cost(new BigDecimal("1000.00"))).isEqualByComparingTo("99.00");
    }

    @Test
    void standard_isFree_atTheThreshold_andAbove() {
        assertThat(new StandardShipping().cost(new BigDecimal("1999.00"))).isEqualByComparingTo("0");
        assertThat(new StandardShipping().cost(new BigDecimal("5000.00"))).isEqualByComparingTo("0");
    }

    @Test
    void standard_justBelowThreshold_stillCharges() {
        assertThat(new StandardShipping().cost(new BigDecimal("1998.99"))).isEqualByComparingTo("99.00");
    }

    @Test
    void express_alwaysChargesTheSameFee() {
        assertThat(new ExpressShipping().cost(new BigDecimal("100.00"))).isEqualByComparingTo("199.00");
        assertThat(new ExpressShipping().cost(new BigDecimal("9000.00"))).isEqualByComparingTo("199.00");
    }

    @Test
    void factory_findsStrategy_ignoringCase() {
        assertThat(factory.get("express").code()).isEqualTo("EXPRESS");
        assertThat(factory.get(" Standard ").code()).isEqualTo("STANDARD");
    }

    @Test
    void factory_defaultsToStandard_whenNothingGiven() {
        assertThat(factory.get(null).code()).isEqualTo("STANDARD");
        assertThat(factory.get("  ").code()).isEqualTo("STANDARD");
    }

    @Test
    void factory_rejectsUnknownMethod() {
        assertThatThrownBy(() -> factory.get("drone"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("drone");
    }
}
