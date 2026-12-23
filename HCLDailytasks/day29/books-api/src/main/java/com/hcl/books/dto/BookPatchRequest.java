package com.hcl.books.dto;

import java.math.BigDecimal;

// Used by PATCH (partial update): every field is OPTIONAL.
// null means "the client did not send it, so leave it unchanged".
public record BookPatchRequest(String title, String isbn, BigDecimal price, Integer pages) {
}
