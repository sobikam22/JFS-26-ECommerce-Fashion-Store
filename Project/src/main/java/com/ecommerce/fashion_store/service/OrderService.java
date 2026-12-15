package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.OrderItemRequestDTO;
import com.ecommerce.fashion_store.dto.OrderItemResponseDTO;
import com.ecommerce.fashion_store.dto.OrderRequestDTO;
import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.dto.OrderStatusUpdateDTO;
import com.ecommerce.fashion_store.exception.BadRequestException;
import com.ecommerce.fashion_store.exception.InvalidStatusTransitionException;
import com.ecommerce.fashion_store.exception.PaymentFailedException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Order;
import com.ecommerce.fashion_store.model.OrderStatus;
import com.ecommerce.fashion_store.model.Variant;
import com.ecommerce.fashion_store.payment.PaymentGateway;
import com.ecommerce.fashion_store.payment.PaymentGatewayFactory;
import com.ecommerce.fashion_store.payment.PaymentResult;
import com.ecommerce.fashion_store.repository.OrderRepository;
import com.ecommerce.fashion_store.repository.VariantRepository;
import com.ecommerce.fashion_store.shipping.ShippingCostStrategy;
import com.ecommerce.fashion_store.shipping.ShippingStrategyFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final VariantRepository variantRepository;
    private final ShippingStrategyFactory shippingStrategyFactory;
    private final PaymentGatewayFactory paymentGatewayFactory;

    public OrderService(OrderRepository orderRepository,
                        VariantRepository variantRepository,
                        ShippingStrategyFactory shippingStrategyFactory,
                        PaymentGatewayFactory paymentGatewayFactory) {
        this.orderRepository = orderRepository;
        this.variantRepository = variantRepository;
        this.shippingStrategyFactory = shippingStrategyFactory;
        this.paymentGatewayFactory = paymentGatewayFactory;
    }

    // One transaction: stock is reduced, shipping is priced, the payment is taken and the order is saved.
    // If ANY step throws (stock, payment, ...), the stock changes made so far are rolled back.
    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        // Fail fast: reject an unknown shipping or payment method before touching the database.
        ShippingCostStrategy shipping = shippingStrategyFactory.get(request.shippingMethod());
        PaymentGateway gateway = paymentGatewayFactory.get(request.paymentMethod());

        Order.Builder builder = Order.builder()
                .customerEmail(request.customerEmail())
                .shippingAddress(request.shippingAddress());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequestDTO item : request.orderItems()) {
            Variant variant = variantRepository.findById(item.variantId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Variant not found with ID: " + item.variantId()));

            if (!variant.getProduct().isActive()) {
                throw new BadRequestException("Product is no longer available: " + variant.getProduct().getName());
            }

            variant.reduceStock(item.quantity());

            subtotal = subtotal.add(variant.getPrice().multiply(BigDecimal.valueOf(item.quantity())));
            builder.addItem(variant, item.quantity(), variant.getPrice());
        }

        BigDecimal shippingFee = shipping.cost(subtotal);
        BigDecimal total = subtotal.add(shippingFee);

        PaymentResult payment = gateway.charge(total);
        if (!payment.success()) {
            throw new PaymentFailedException(payment.message());
        }

        Order order = builder
                .shipping(shipping.code(), shippingFee)
                .totalAmount(total)
                .paymentReference(payment.reference())
                .status(OrderStatus.PAID.name())
                .build();

        return mapToResponseDTO(orderRepository.save(order));
    }

    // Order tracking: move an order along PAID -> SHIPPED -> DELIVERED, or cancel it before it ships.
    @Transactional
    public OrderResponseDTO updateOrderStatus(Long id, OrderStatusUpdateDTO request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));

        OrderStatus current = OrderStatus.from(order.getStatus());
        OrderStatus target = OrderStatus.from(request.status());

        if (!current.canMoveTo(target)) {
            throw new InvalidStatusTransitionException(
                    "Cannot change an order from " + current + " to " + target);
        }

        if (target == OrderStatus.CANCELLED) {
            // The goods never left the shop, so the reserved stock goes back on the shelf.
            order.getOrderItems().forEach(item -> item.getVariant().increaseStock(item.getQuantity()));
        }
        if (target == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now(ZoneOffset.UTC));
        }

        order.setStatus(target.name());
        return mapToResponseDTO(order);   // managed entity: JPA saves the change at commit
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        return mapToResponseDTO(order);
    }

    // Until login exists, tracking is by email. It becomes "my orders" (from the JWT) with Spring Security.
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrders(String customerEmail) {
        List<Order> orders = (customerEmail == null || customerEmail.isBlank())
                ? orderRepository.findAll()
                : orderRepository.findByCustomerEmail(customerEmail.trim());
        return orders.stream().map(this::mapToResponseDTO).toList();
    }

    private OrderResponseDTO mapToResponseDTO(Order order) {
        List<OrderItemResponseDTO> items = order.getOrderItems().stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getId(),
                        item.getVariant().getId(),
                        item.getVariant().getSku(),
                        item.getVariant().getProduct().getName(),
                        item.getQuantity(),
                        item.getPriceAtPurchase(),
                        item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getCustomerEmail(),
                order.getShippingAddress(),
                order.getShippingMethod(),
                order.getShippingFee(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getPaymentReference(),
                order.getOrderDate(),
                order.getDeliveredAt(),
                items);
    }
}
