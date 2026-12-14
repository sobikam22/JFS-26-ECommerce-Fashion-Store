package com.ecommerce.fashion_store.payment;

import com.ecommerce.fashion_store.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentGatewayFactory {

    private final Map<String, PaymentGateway> gatewaysByMethod;

    public PaymentGatewayFactory(List<PaymentGateway> gateways) {
        this.gatewaysByMethod = gateways.stream()
                .collect(Collectors.toMap(g -> g.method().toUpperCase(), Function.identity()));
    }

    public PaymentGateway get(String method) {
        if (method == null || method.isBlank()) {
            throw new BadRequestException("Payment method is required. Use one of "
                    + new TreeSet<>(gatewaysByMethod.keySet()));
        }
        return Optional.ofNullable(gatewaysByMethod.get(method.trim().toUpperCase()))
                .orElseThrow(() -> new BadRequestException("Unknown payment method: " + method
                        + ". Use one of " + new TreeSet<>(gatewaysByMethod.keySet())));
    }
}
