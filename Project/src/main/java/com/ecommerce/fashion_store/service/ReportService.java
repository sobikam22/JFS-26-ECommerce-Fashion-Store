package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.constants.StoreConstants;
import com.ecommerce.fashion_store.dto.BestsellerDTO;
import com.ecommerce.fashion_store.exception.BadRequestException;
import com.ecommerce.fashion_store.model.OrderItem;
import com.ecommerce.fashion_store.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderRepository orderRepository;

    public ReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // STREAMS: filter -> flatMap -> groupingBy -> map -> sorted -> limit.
    // Fine for a training project. With millions of orders you would do this in SQL (GROUP BY),
    // the way queries.sql Q1 does.
    @Transactional(readOnly = true)
    public List<BestsellerDTO> getBestsellers(int limit) {
        if (limit < 1 || limit > StoreConstants.MAX_REPORT_LIMIT) {
            throw new BadRequestException("limit must be between 1 and " + StoreConstants.MAX_REPORT_LIMIT);
        }

        Map<String, List<OrderItem>> itemsByProduct = orderRepository.findAll().stream()
                .filter(order -> StoreConstants.REVENUE_STATUSES.contains(order.getStatus()))
                .flatMap(order -> order.getOrderItems().stream())
                .collect(Collectors.groupingBy(item -> item.getVariant().getProduct().getName()));

        return itemsByProduct.entrySet().stream()
                .map(entry -> toBestseller(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(BestsellerDTO::unitsSold).reversed()
                        .thenComparing(BestsellerDTO::revenue, Comparator.reverseOrder())
                        .thenComparing(BestsellerDTO::productName))
                .limit(limit)
                .toList();
    }

    private BestsellerDTO toBestseller(String productName, List<OrderItem> items) {
        int units = items.stream().mapToInt(OrderItem::getQuantity).sum();
        BigDecimal revenue = items.stream()
                .map(item -> item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new BestsellerDTO(productName, units, revenue);
    }
}
