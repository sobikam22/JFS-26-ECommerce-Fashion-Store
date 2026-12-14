package com.ecommerce.fashion_store.payment.external;

import java.util.UUID;

// Pretend third-party card SDK. Notice its API is NOT like ours:
// it wants amounts in paise (long) and answers with numeric codes.
// We cannot change it, so the adapter translates.
public class ExternalCardProcessor {

    public record Response(String code, String transactionId) {
    }

    private static final long MAX_PAISE = 10_000_000L; // 1,00,000 rupees

    public Response authorize(long amountInPaise) {
        if (amountInPaise > MAX_PAISE) {
            return new Response("05", null);           // 05 = declined
        }
        return new Response("00", UUID.randomUUID().toString().substring(0, 8).toUpperCase()); // 00 = approved
    }
}
