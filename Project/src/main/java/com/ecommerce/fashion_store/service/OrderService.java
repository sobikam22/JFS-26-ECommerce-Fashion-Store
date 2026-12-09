package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.OrderItemRequestDTO;
import com.ecommerce.fashion_store.dto.OrderItemResponseDTO;
import com.ecommerce.fashion_store.dto.OrderRequestDTO;
import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.exception.InsufficientStockException;
import com.ecommerce.fashion_store.exception.ResourceNotFoundException;
import com.ecommerce.fashion_store.model.Order;
import com.ecommerce.fashion_store.model.OrderItem;
import com.ecommerce.fashion_store.model.Product;
import com.ecommerce.fashion_store.repository.OrderRepository;
import com.ecommerce.fashion_store.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // Constructor injection: fields are final, and a unit test can pass mocks in directly.
    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // One transaction: if ANY item fails, every stock change made so far is rolled back.
    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO requestDTO) {
        Order order = new Order();
        order.setCustomerEmail(requestDTO.getCustomerEmail());
        order.setShippingAddress(requestDTO.getShippingAddress());
        order.setStatus("PLACED");

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequestDTO itemDTO : requestDTO.getOrderItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with ID: " + itemDTO.getProductId()));

            if (product.getStockQuantity() < itemDTO.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName()
                        + " (Available: " + product.getStockQuantity()
                        + ", Requested: " + itemDTO.getQuantity() + ")");
            }

            // No productRepository.save() needed: the product is a managed entity inside the
            // transaction, so JPA writes the changed stock automatically at commit (dirty checking).
            product.setStockQuantity(product.getStockQuantity() - itemDTO.getQuantity());

            BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(subTotal);

            // Price is copied onto the item, so a later price change cannot rewrite old orders.
            order.addOrderItem(new OrderItem(order, product, itemDTO.getQuantity(), product.getPrice()));
        }

        order.setTotalAmount(totalAmount);
        return mapToResponseDTO(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + id));
        return mapToResponseDTO(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    private OrderResponseDTO mapToResponseDTO(Order order) {
        List<OrderItemResponseDTO> itemDTOs = order.getOrderItems().stream()
                .map(item -> new OrderItemResponseDTO(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPriceAtPurchase(),
                        item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();

        return new OrderResponseDTO(
                order.getId(),
                order.getCustomerEmail(),
                order.getShippingAddress(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                itemDTOs);
    }
}