package com.ecommerce.fashion_store.controller;

import com.ecommerce.fashion_store.dto.OrderItemResponseDTO;
import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.dto.OrderStatusUpdateDTO;
import com.ecommerce.fashion_store.exception.InsufficientStockException;
import com.ecommerce.fashion_store.exception.InvalidStatusTransitionException;
import com.ecommerce.fashion_store.exception.PaymentFailedException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    private static final String VALID_ORDER_JSON = """
            {
              "customerEmail": "asha@example.com",
              "shippingAddress": "12 Gandhi Road, Erode",
              "paymentMethod": "CARD",
              "orderItems": [ { "variantId": 5, "quantity": 2 } ]
            }
            """;

    private OrderResponseDTO sampleOrder() {
        OrderItemResponseDTO item = new OrderItemResponseDTO(1L, 5L, "SH-001-M-SKY", "Slim Fit Shirt",
                2, new BigDecimal("1000.00"), new BigDecimal("2000.00"));
        return new OrderResponseDTO(1L, "asha@example.com", "12 Gandhi Road, Erode", "STANDARD",
                BigDecimal.ZERO, new BigDecimal("2000.00"), "PAID", "CARD-AB12CD34",
                LocalDateTime.of(2026, 12, 22, 10, 0), null, List.of(item));
    }

    @Test
    void createOrder_withValidBody_returns201() throws Exception {
        when(orderService.createOrder(any())).thenReturn(sampleOrder());

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_ORDER_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.totalAmount").value(2000.00))
                .andExpect(jsonPath("$.orderItems[0].quantity").value(2));
    }

    @Test
    void createOrder_withInvalidEmail_returns400WithFieldError() throws Exception {
        String invalid = VALID_ORDER_JSON.replace("asha@example.com", "not-an-email");

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerEmail").value("Invalid email format"));
    }

    @Test
    void createOrder_withNoItems_returns400() throws Exception {
        String noItems = VALID_ORDER_JSON.replaceAll("\"orderItems\": \\[.*\\]", "\"orderItems\": []");

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(noItems))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.orderItems").value("Order must contain at least one item"));
    }

    @Test
    void createOrder_whenStockIsTooLow_returns409() throws Exception {
        when(orderService.createOrder(any()))
                .thenThrow(new InsufficientStockException("Insufficient stock for SKU SH-001-M-SKY (Available: 1, Requested: 2)"));

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_ORDER_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Insufficient stock"));
    }

    @Test
    void createOrder_whenPaymentIsDeclined_returns402() throws Exception {
        when(orderService.createOrder(any())).thenThrow(new PaymentFailedException("Card declined (code 05)"));

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_ORDER_JSON))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.title").value("Payment failed"));
    }

    @Test
    void getOrder_whenMissing_returns404() throws Exception {
        when(orderService.getOrderById(7L)).thenThrow(new ResourceNotFoundException("Order not found with ID: 7"));

        mockMvc.perform(get("/api/v1/orders/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Order not found with ID: 7"));
    }

    @Test
    void getOrders_returnsTheList() throws Exception {
        when(orderService.getOrders(null)).thenReturn(List.of(sampleOrder()));

        mockMvc.perform(get("/api/v1/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].customerEmail").value("asha@example.com"));
    }

    @Test
    void updateStatus_withIllegalTransition_returns409() throws Exception {
        when(orderService.updateOrderStatus(eq(1L), any(OrderStatusUpdateDTO.class)))
                .thenThrow(new InvalidStatusTransitionException("Cannot change status from DELIVERED to PLACED"));

        mockMvc.perform(patch("/api/v1/orders/1/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"PLACED\" }"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Invalid status change"));
    }

    @Test
    void updateStatus_withBlankStatus_returns400() throws Exception {
        mockMvc.perform(patch("/api/v1/orders/1/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"\" }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").value("Status is required"));
    }
}
