package com.ecommerce.fashion_store.payment;

public record PaymentResult(boolean success, String reference, String message) {

    public static PaymentResult approved(String reference) {
        return new PaymentResult(true, reference, "Approved");
    }

    public static PaymentResult declined(String message) {
        return new PaymentResult(false, null, message);
    }
}
