package com.hcl.books.dto;

import java.math.BigDecimal;

// Used by POST (create) and PUT (replace the WHOLE book): every field is expected.
public record BookRequest(String title, String isbn, BigDecimal price, Integer pages) {
}
