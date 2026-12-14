package com.ecommerce.fashion_store.shipping;

import com.ecommerce.fashion_store.constants.StoreConstants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ExpressShipping implements ShippingCostStrategy {

    @Override
    public String code() {
        return "EXPRESS";
    }

    @Override
    public BigDecimal cost(BigDecimal orderSubtotal) {
        return StoreConstants.EXPRESS_SHIPPING_FEE;
    }
}
