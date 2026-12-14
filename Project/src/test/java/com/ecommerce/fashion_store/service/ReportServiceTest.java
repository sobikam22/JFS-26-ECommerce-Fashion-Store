package com.ecommerce.fashion_store.service;

import com.ecommerce.fashion_store.dto.BestsellerDTO;
import com.ecommerce.fashion_store.exception.BadRequestException;
import com.ecommerce.fashion_store.model.Category;
import com.ecommerce.fashion_store.model.Order;
import com.ecommerce.fashion_store.model.Product;
import com.ecommerce.fashion_store.model.Variant;
import com.ecommerce.fashion_store.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ReportService reportService;

    private Variant variant(String productName, String price) {
        Product product = new Product(productName, "d", new Category("Cat", null));
        return new Variant(product, productName + "-SKU", "M", "Blue", new BigDecimal(price), 100);
    }

    private Order order(String status, Variant v, int quantity) {
        return Order.builder().customerEmail("a@b.com").shippingAddress("x").status(status)
                .addItem(v, quantity, v.getPrice()).build();
    }

    @Test
    void bestsellers_groupsByProduct_sortsByUnits_andIgnoresCancelledOrders() {
        Variant shirt = variant("Shirt", "1000.00");
        Variant jeans = variant("Jeans", "2000.00");
        Variant saree = variant("Saree", "5000.00");

        when(orderRepository.findAll()).thenReturn(List.of(
                order("PAID", shirt, 2),
                order("DELIVERED", shirt, 3),
                order("PAID", jeans, 4),
                order("CANCELLED", saree, 50)));       // must not count

        List<BestsellerDTO> result = reportService.getBestsellers(5);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).productName()).isEqualTo("Shirt");
        assertThat(result.get(0).unitsSold()).isEqualTo(5);
        assertThat(result.get(0).revenue()).isEqualByComparingTo("5000.00");
        assertThat(result.get(1).productName()).isEqualTo("Jeans");
        assertThat(result.get(1).revenue()).isEqualByComparingTo("8000.00");
    }

    @Test
    void bestsellers_tieOnUnits_isBrokenByRevenue() {
        Variant cheap = variant("Cheap Tee", "500.00");
        Variant pricey = variant("Pricey Coat", "4000.00");

        when(orderRepository.findAll()).thenReturn(List.of(
                order("PAID", cheap, 3),
                order("PAID", pricey, 3)));

        List<BestsellerDTO> result = reportService.getBestsellers(5);

        assertThat(result.get(0).productName()).isEqualTo("Pricey Coat");
    }

    @Test
    void bestsellers_respectsTheLimit() {
        when(orderRepository.findAll()).thenReturn(List.of(
                order("PAID", variant("A", "100.00"), 3),
                order("PAID", variant("B", "100.00"), 2),
                order("PAID", variant("C", "100.00"), 1)));

        assertThat(reportService.getBestsellers(2)).hasSize(2);
    }

    @Test
    void bestsellers_rejectsBadLimit() {
        assertThatThrownBy(() -> reportService.getBestsellers(0)).isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> reportService.getBestsellers(21)).isInstanceOf(BadRequestException.class);
    }
}
