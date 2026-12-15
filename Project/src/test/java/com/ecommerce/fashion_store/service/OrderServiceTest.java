package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.OrderItemRequestDTO;
import com.ecommerce.fashion_store.dto.OrderRequestDTO;
import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.exception.BadRequestException;
import com.ecommerce.fashion_store.exception.InsufficientStockException;
import com.ecommerce.fashion_store.exception.PaymentFailedException;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private VariantRepository variantRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        // Repositories are mocks (no database). The shipping and payment parts are the REAL classes.
        orderService = new OrderService(
                orderRepository,
                variantRepository,
                new ShippingStrategyFactory(List.of(new StandardShipping(), new ExpressShipping())),
                new PaymentGatewayFactory(List.of(new CardPaymentAdapter(), new UpiPaymentAdapter())));
    }

    private Variant variant(long id, String price, int stock) {
        Product product = new Product("Slim Fit Shirt", "Cotton", new Category("Shirts", null));
        Variant v = new Variant(product, "SH-001-M-BLU", "M", "Blue", new BigDecimal(price), stock);
        v.setId(id);
        return v;
    }

    private OrderRequestDTO request(String shipping, String payment, long variantId, int quantity) {
        return new OrderRequestDTO("asha@example.com", "12 Gandhi Road, Coimbatore", shipping, payment,
                List.of(new OrderItemRequestDTO(variantId, quantity)));
    }

    @Test
    void createOrder_standardShippingFreeAboveThreshold_paidByCard() {
        Variant v = variant(1L, "1000.00", 10);
        when(variantRepository.findById(1L)).thenReturn(Optional.of(v));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponseDTO response = orderService.createOrder(request("STANDARD", "CARD", 1L, 2));

        assertThat(v.getStockQty()).isEqualTo(8);
        assertThat(response.shippingFee()).isEqualByComparingTo("0");
        assertThat(response.totalAmount()).isEqualByComparingTo("2000.00");
        assertThat(response.status()).isEqualTo("PAID");
        assertThat(response.paymentReference()).startsWith("CARD-");
        assertThat(response.orderItems()).hasSize(1);
    }

    @Test
    void createOrder_smallOrder_paysStandardShippingFee() {
        when(variantRepository.findById(1L)).thenReturn(Optional.of(variant(1L, "1000.00", 10)));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponseDTO response = orderService.createOrder(request(null, "UPI", 1L, 1));

        assertThat(response.shippingMethod()).isEqualTo("STANDARD");
        assertThat(response.shippingFee()).isEqualByComparingTo("99.00");
        assertThat(response.totalAmount()).isEqualByComparingTo("1099.00");
        assertThat(response.paymentReference()).startsWith("UPI-");
    }

    @Test
    void createOrder_expressShipping_addsExpressFee() {
        when(variantRepository.findById(1L)).thenReturn(Optional.of(variant(1L, "1000.00", 10)));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponseDTO response = orderService.createOrder(request("express", "CARD", 1L, 3));

        assertThat(response.shippingFee()).isEqualByComparingTo("199.00");
        assertThat(response.totalAmount()).isEqualByComparingTo("3199.00");
    }

    @Test
    void createOrder_whenPaymentDeclined_throws_andOrderIsNotSaved() {
        // 2 x 60,000 = 120,000 which is above the gateway limit.
        when(variantRepository.findById(1L)).thenReturn(Optional.of(variant(1L, "60000.00", 10)));

        assertThatThrownBy(() -> orderService.createOrder(request("STANDARD", "CARD", 1L, 2)))
                .isInstanceOf(PaymentFailedException.class)
                .hasMessageContaining("declined");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_whenStockTooLow_throws_andSavesNothing() {
        when(variantRepository.findById(1L)).thenReturn(Optional.of(variant(1L, "1000.00", 1)));

        assertThatThrownBy(() -> orderService.createOrder(request("STANDARD", "CARD", 1L, 5)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_whenVariantMissing_throwsNotFound() {
        when(variantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(request("STANDARD", "CARD", 99L, 1)))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_withUnknownPaymentMethod_failsBeforeTouchingTheDatabase() {
        assertThatThrownBy(() -> orderService.createOrder(request("STANDARD", "bitcoin", 1L, 1)))
                .isInstanceOf(BadRequestException.class);

        verify(variantRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrderById_whenMissing_throwsNotFound() {
        when(orderRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(7L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createOrder_whenProductWasDeactivated_isRefused() {
        Variant v = variant(1L, "1000.00", 10);
        v.getProduct().setActive(false);
        when(variantRepository.findById(1L)).thenReturn(Optional.of(v));

        assertThatThrownBy(() -> orderService.createOrder(request("STANDARD", "CARD", 1L, 1)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("no longer available");

        assertThat(v.getStockQty()).isEqualTo(10);
        verify(orderRepository, never()).save(any());
    }
}
