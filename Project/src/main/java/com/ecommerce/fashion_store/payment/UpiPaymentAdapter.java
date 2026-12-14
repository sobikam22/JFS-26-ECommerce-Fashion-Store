package com.ecommerce.fashion_store.payment;

import com.ecommerce.fashion_store.payment.external.ExternalUpiClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class UpiPaymentAdapter implements PaymentGateway {

    private final ExternalUpiClient client = new ExternalUpiClient();

    @Override
    public String method() {
        return "UPI";
    }

    @Override
    public PaymentResult charge(BigDecimal amount) {
        // double is used ONLY here, because the outside SDK demands it. Our own code stays on BigDecimal.
        ExternalUpiClient.UpiStatus status = client.collect(amount.doubleValue());

        return "SUCCESS".equals(status.status())
                ? PaymentResult.approved("UPI-" + status.reference())
                : PaymentResult.declined("UPI payment failed");
    }
}
