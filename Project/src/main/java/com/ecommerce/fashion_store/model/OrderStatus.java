package com.ecommerce.fashion_store.model;

import com.ecommerce.fashion_store.exception.BadRequestException;

import java.util.Arrays;

// The life of an order. The rules for "what may follow what" live here, in one place.
public enum OrderStatus {
    PLACED, PAID, SHIPPED, DELIVERED, CANCELLED;

    public boolean canMoveTo(OrderStatus next) {
        return switch (this) {
            case PLACED -> next == PAID || next == CANCELLED;
            case PAID -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;     // end of the road
        };
    }

    // Turns request text ("shipped", " Shipped ") into the enum, or a clear 400 error.
    public static OrderStatus from(String text) {
        if (text == null || text.isBlank()) {
            throw new BadRequestException("Status is required. Use one of " + Arrays.toString(values()));
        }
        try {
            return valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Unknown status: " + text + ". Use one of " + Arrays.toString(values()));
        }
    }
}
