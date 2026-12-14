package com.ecommerce.fashion_store.payment.external;

import java.util.UUID;

// Pretend third-party UPI SDK: takes rupees as a double and answers with a status word.
public class ExternalUpiClient {

    public record UpiStatus(String status, String reference) {
    }

    private static final double MAX_RUPEES = 100_000.0;

    public UpiStatus collect(double rupees) {
        if (rupees > MAX_RUPEES) {
            return new UpiStatus("FAILURE", null);
        }
        return new UpiStatus("SUCCESS", UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }
}
