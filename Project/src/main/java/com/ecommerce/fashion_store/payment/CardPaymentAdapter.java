package com.ecommerce.fashion_store.payment;

import com.ecommerce.fashion_store.payment.external.ExternalCardProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

// ADAPTER: makes the card SDK (paise, numeric codes) look like our PaymentGateway (BigDecimal, PaymentResult).
@Component
public class CardPaymentAdapter implements PaymentGateway {

    private final ExternalCardProcessor processor = new ExternalCardProcessor();

    @Override
    public String method() {
        return "CARD";
    }

    @Override
    public PaymentResult charge(BigDecimal amount) {
        long paise = amount.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        ExternalCardProcessor.Response response = processor.authorize(paise);

        return "00".equals(response.code())
                ? PaymentResult.approved("CARD-" + response.transactionId())
                : PaymentResult.declined("Card declined (code " + response.code() + ")");
    }
}
