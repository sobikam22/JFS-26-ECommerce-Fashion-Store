package com.ecommerce.fashion_store.constants;

import java.math.BigDecimal;
import java.util.List;

// One place for business numbers, so no "magic numbers" are scattered through the code.
public final class StoreConstants {

    private StoreConstants() {
    }

    public static final String DEFAULT_SHIPPING_METHOD = "STANDARD";

    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("1999.00");
    public static final BigDecimal STANDARD_SHIPPING_FEE = new BigDecimal("99.00");
    public static final BigDecimal EXPRESS_SHIPPING_FEE = new BigDecimal("199.00");

    // Largest single payment the (mock) gateways accept.
    public static final BigDecimal PAYMENT_LIMIT = new BigDecimal("100000.00");

    // Orders in these statuses count as real sales in reports.
    public static final List<String> REVENUE_STATUSES = List.of("PAID", "SHIPPED", "DELIVERED");

    public static final int MAX_REPORT_LIMIT = 20;

    // Paging for list endpoints (NFR: default page 20, never more than 100).
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    // Product lists may be sorted by these fields only (a whitelist stops sorting by anything odd).
    public static final List<String> PRODUCT_SORT_FIELDS = List.of("name", "createdAt");
}
