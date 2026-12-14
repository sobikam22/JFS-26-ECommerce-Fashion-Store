package com.ecommerce.fashion_store.payment;

import com.ecommerce.fashion_store.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentGatewayTest {

    private final PaymentGatewayFactory factory =
            new PaymentGatewayFactory(List.of(new CardPaymentAdapter(), new UpiPaymentAdapter()));

    @Test
    void card_approvesNormalAmount() {
        PaymentResult result = new CardPaymentAdapter().charge(new BigDecimal("1099.50"));

        assertThat(result.success()).isTrue();
        assertThat(result.reference()).startsWith("CARD-");
    }

    @Test
    void card_acceptsExactlyTheLimit_butDeclinesAbove() {
        assertThat(new CardPaymentAdapter().charge(new BigDecimal("100000.00")).success()).isTrue();

        PaymentResult declined = new CardPaymentAdapter().charge(new BigDecimal("100000.01"));
        assertThat(declined.success()).isFalse();
        assertThat(declined.message()).contains("declined");
    }

    @Test
    void upi_approvesNormalAmount_andDeclinesAboveLimit() {
        PaymentResult ok = new UpiPaymentAdapter().charge(new BigDecimal("500.00"));
        assertThat(ok.success()).isTrue();
        assertThat(ok.reference()).startsWith("UPI-");

        assertThat(new UpiPaymentAdapter().charge(new BigDecimal("100000.01")).success()).isFalse();
    }

    @Test
    void factory_findsGateway_ignoringCase() {
        assertThat(factory.get("card").method()).isEqualTo("CARD");
        assertThat(factory.get("Upi").method()).isEqualTo("UPI");
    }

    @Test
    void factory_rejectsUnknownOrMissingMethod() {
        assertThatThrownBy(() -> factory.get("bitcoin"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("bitcoin");
        assertThatThrownBy(() -> factory.get(null)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> factory.get(" ")).isInstanceOf(BadRequestException.class);
    }
}
