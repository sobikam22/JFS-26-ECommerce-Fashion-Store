package com.ecommerce.fashion_store.payment;

import java.math.BigDecimal;

// The interface OUR code uses. Each adapter makes one outside service fit it.
public interface PaymentGateway {

    // "CARD", "UPI": the name a customer sends in the request.
    String method();

    PaymentResult charge(BigDecimal amount);
}
