package com.ecommerce.fashion_store.shipping;

import com.ecommerce.fashion_store.constants.StoreConstants;
import com.ecommerce.fashion_store.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

// FACTORY: turns the text "EXPRESS" from a request into the right strategy object.
// Spring injects EVERY ShippingCostStrategy bean, so adding a new strategy needs no change here.
@Component
public class ShippingStrategyFactory {

    private final Map<String, ShippingCostStrategy> strategiesByCode;

    public ShippingStrategyFactory(List<ShippingCostStrategy> strategies) {
        this.strategiesByCode = strategies.stream()
                .collect(Collectors.toMap(s -> s.code().toUpperCase(), Function.identity()));
    }

    public ShippingCostStrategy get(String code) {
        String key = (code == null || code.isBlank())
                ? StoreConstants.DEFAULT_SHIPPING_METHOD
                : code.trim().toUpperCase();

        return Optional.ofNullable(strategiesByCode.get(key))
                .orElseThrow(() -> new BadRequestException("Unknown shipping method: " + code
                        + ". Use one of " + new TreeSet<>(strategiesByCode.keySet())));
    }
}
