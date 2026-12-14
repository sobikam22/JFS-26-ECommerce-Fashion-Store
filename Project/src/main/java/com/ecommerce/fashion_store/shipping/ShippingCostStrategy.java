package com.ecommerce.fashion_store.shipping;

import java.math.BigDecimal;

// STRATEGY pattern: one interface, many interchangeable ways to price shipping.
public interface ShippingCostStrategy {

    // The name a customer sends in the request, for example "EXPRESS".
    String code();

    BigDecimal cost(BigDecimal orderSubtotal);
}
