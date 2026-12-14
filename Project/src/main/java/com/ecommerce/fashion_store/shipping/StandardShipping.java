package com.ecommerce.fashion_store.shipping;

import com.ecommerce.fashion_store.constants.StoreConstants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class StandardShipping implements ShippingCostStrategy {

    @Override
    public String code() {
        return "STANDARD";
    }

    // Free once the order reaches the threshold, otherwise a flat fee.
    @Override
    public BigDecimal cost(BigDecimal orderSubtotal) {
        return orderSubtotal.compareTo(StoreConstants.FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO
                : StoreConstants.STANDARD_SHIPPING_FEE;
    }
}
