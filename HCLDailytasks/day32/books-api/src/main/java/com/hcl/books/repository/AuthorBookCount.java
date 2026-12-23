package com.hcl.books.repository;

// Interface projection: Spring fills it from the columns of the native query (aliases authorName, bookCount).
public interface AuthorBookCount {
    String getAuthorName();

    Long getBookCount();
}
