package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.OrderItemRequestDTO;
import com.ecommerce.fashion_store.dto.OrderRequestDTO;
import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.exception.InsufficientStockException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Order;
import com.ecommerce.fashion_store.model.Product;
import com.ecommerce.fashion_store.repository.OrderRepository;
import com.ecommerce.fashion_store.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    private Product shirt(int stock) {
        Product p = new Product("Slim Fit Shirt", "Cotton", new BigDecimal("1000.00"), "Shirts", "M", "Blue", stock);
        p.setId(1L);
        return p;
    }

    private OrderRequestDTO request(long productId, int quantity) {
        OrderRequestDTO dto = new OrderRequestDTO();
        dto.setCustomerEmail("asha@example.com");
        dto.setShippingAddress("12 Gandhi Road, Coimbatore");
        dto.setOrderItems(List.of(new OrderItemRequestDTO(productId, quantity)));
        return dto;
    }

    @Test
    void createOrder_reducesStock_andCalculatesTotal() {
        Product product = shirt(10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponseDTO response = orderService.createOrder(request(1L, 2));

        assertThat(product.getStockQuantity()).isEqualTo(8);
        assertThat(response.getTotalAmount()).isEqualByComparingTo("2000.00");
        assertThat(response.getStatus()).isEqualTo("PLACED");
        assertThat(response.getOrderItems()).hasSize(1);
    }

    @Test
    void createOrder_whenStockTooLow_throws_andSavesNothing() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(shirt(1)));

        assertThatThrownBy(() -> orderService.createOrder(request(1L, 5)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_whenProductMissing_throwsNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(request(99L, 1)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrderById_whenMissing_throwsNotFound() {
        when(orderRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(7L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}