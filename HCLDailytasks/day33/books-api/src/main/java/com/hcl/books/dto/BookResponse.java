package com.hcl.books.dto;

import com.fasterxml.jackson.annotation.JsonRootName;

import java.math.BigDecimal;

@JsonRootName("book")
public record BookResponse(Long id, String title, String isbn, BigDecimal price, Integer pages, Long authorId) {
}
