package com.ecommerce.fashion_store.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequestDTO(
        @NotBlank(message = "Customer email is required")
        @Email(message = "Invalid email format")
        String customerEmail,

        @NotBlank(message = "Shipping address is required")
        String shippingAddress,

        // Optional: STANDARD (default) or EXPRESS.
        String shippingMethod,

        @NotBlank(message = "Payment method is required (CARD or UPI)")
        String paymentMethod,

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        List<OrderItemRequestDTO> orderItems) {
}
