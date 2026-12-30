package com.hcl.books.dto;

import com.fasterxml.jackson.annotation.JsonRootName;

// @JsonRootName gives the XML root element a friendly name: <author>...</author>
@JsonRootName("author")
public record AuthorResponse(Long id, String name, String email) {
}
