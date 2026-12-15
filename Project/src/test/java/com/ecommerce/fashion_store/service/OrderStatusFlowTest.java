package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.dto.OrderStatusUpdateDTO;
import com.ecommerce.fashion_store.exception.BadRequestException;
import com.ecommerce.fashion_store.exception.InvalidStatusTransitionException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Category;
import com.ecommerce.fashion_store.model.Order;
import com.ecommerce.fashion_store.model.Product;
import com.ecommerce.fashion_store.model.Variant;
import com.ecommerce.fashion_store.payment.CardPaymentAdapter;
import com.ecommerce.fashion_store.payment.PaymentGatewayFactory;
import com.ecommerce.fashion_store.payment.UpiPaymentAdapter;
import com.ecommerce.fashion_store.repository.OrderRepository;
import com.ecommerce.fashion_store.repository.VariantRepository;
import com.ecommerce.fashion_store.shipping.ExpressShipping;
import com.ecommerce.fashion_store.shipping.ShippingStrategyFactory;
import com.ecommerce.fashion_store.shipping.StandardShipping;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderStatusFlowTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private VariantRepository variantRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository,
                variantRepository,
                new ShippingStrategyFactory(List.of(new StandardShipping(), new ExpressShipping())),
                new PaymentGatewayFactory(List.of(new CardPaymentAdapter(), new UpiPaymentAdapter())));
    }

    private Variant variant(int stock) {
        Product product = new Product("Slim Fit Shirt", "Cotton", new Category("Shirts", null));
        Variant v = new Variant(product, "SH-001-M-BLU", "M", "Blue", new BigDecimal("1000.00"), stock);
        v.setId(1L);
        return v;
    }

    private Order order(String status, Variant variant, int quantity) {
        Order order = Order.builder().customerEmail("asha@example.com").shippingAddress("12 Gandhi Road")
                .status(status).addItem(variant, quantity, variant.getPrice()).build();
        order.setId(5L);
        return order;
    }

    private OrderStatusUpdateDTO status(String value) {
        return new OrderStatusUpdateDTO(value);
    }

    @Test
    void paidToShipped_works_andDoesNotSetDeliveryDate() {
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("PAID", variant(8), 2)));

        OrderResponseDTO response = orderService.updateOrderStatus(5L, status("SHIPPED"));

        assertThat(response.status()).isEqualTo("SHIPPED");
        assertThat(response.deliveredAt()).isNull();
    }

    @Test
    void shippedToDelivered_setsTheDeliveryDate() {
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("SHIPPED", variant(8), 2)));

        OrderResponseDTO response = orderService.updateOrderStatus(5L, status("delivered"));

        assertThat(response.status()).isEqualTo("DELIVERED");
        assertThat(response.deliveredAt()).isNotNull();
    }

    @Test
    void cancellingAPaidOrder_putsTheStockBack() {
        Variant v = variant(8);                       // 10 were on the shelf, 2 were reserved by this order
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("PAID", v, 2)));

        OrderResponseDTO response = orderService.updateOrderStatus(5L, status("CANCELLED"));

        assertThat(response.status()).isEqualTo("CANCELLED");
        assertThat(v.getStockQty()).isEqualTo(10);
    }

    @Test
    void cancellingAShippedOrder_isRefused_andStockIsUntouched() {
        Variant v = variant(8);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("SHIPPED", v, 2)));

        assertThatThrownBy(() -> orderService.updateOrderStatus(5L, status("CANCELLED")))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("SHIPPED");

        assertThat(v.getStockQty()).isEqualTo(8);
    }

    @Test
    void goingBackwards_isRefused() {
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("DELIVERED", variant(8), 2)));

        assertThatThrownBy(() -> orderService.updateOrderStatus(5L, status("SHIPPED")))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void sameStatusAgain_isRefused() {
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("SHIPPED", variant(8), 2)));

        assertThatThrownBy(() -> orderService.updateOrderStatus(5L, status("SHIPPED")))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void unknownStatus_isABadRequest() {
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order("PAID", variant(8), 2)));

        assertThatThrownBy(() -> orderService.updateOrderStatus(5L, status("teleported")))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void missingOrder_isNotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrderStatus(99L, status("SHIPPED")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getOrders_withEmail_asksTheRepositoryForThatCustomerOnly() {
        when(orderRepository.findByCustomerEmail("asha@example.com"))
                .thenReturn(List.of(order("PAID", variant(8), 1)));

        assertThat(orderService.getOrders(" asha@example.com ")).hasSize(1);
    }
}
