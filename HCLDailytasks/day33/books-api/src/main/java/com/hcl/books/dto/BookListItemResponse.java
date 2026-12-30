package com.hcl.books.dto;

import java.math.BigDecimal;
import java.util.List;

public record BookListItemResponse(Long id, String title, String isbn, BigDecimal price, Integer pages,
                                   String authorName, int availableCopies, List<String> tags) {
}
