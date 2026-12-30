package com.hcl.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

// The business rule behind @ValidIsbn: the ISBN check-digit algorithm.
public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // null / blank are NOT this validator's job: @NotBlank reports them.
        // (One rule per annotation keeps the error messages clear.)
        if (value == null || value.isBlank()) {
            return true;
        }
        return isValidIsbn(value);
    }

    // "978-0-13-468599-1" -> "9780134685991" (hyphens and spaces are allowed in the input)
    public static String normalize(String raw) {
        return raw == null ? null : raw.replace("-", "").replace(" ", "").toUpperCase();
    }

    public static boolean isValidIsbn(String raw) {
        String isbn = normalize(raw);
        if (isbn == null) {
            return false;
        }
        if (isbn.length() == 10) {
            return isValidIsbn10(isbn);
        }
        if (isbn.length() == 13) {
            return isValidIsbn13(isbn);
        }
        return false;
    }

    // ISBN-10: digits multiplied by 10,9,...,1 must add up to a multiple of 11 (last char may be X = 10)
    private static boolean isValidIsbn10(String s) {
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            char c = s.charAt(i);
            int value;
            if (c == 'X' && i == 9) {
                value = 10;
            } else if (c >= '0' && c <= '9') {
                value = c - '0';
            } else {
                return false;
            }
            sum += value * (10 - i);
        }
        return sum % 11 == 0;
    }

    // ISBN-13: digits multiplied by 1,3,1,3,... must add up to a multiple of 10
    private static boolean isValidIsbn13(String s) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
            int digit = c - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }
}
