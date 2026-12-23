package com.ecommerce.fashion_store.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class SkuValidator implements ConstraintValidator<ValidSku, String> {

    // 2-4 capital letters, "-", 3 digits, "-", size (1-4 capitals/digits), "-", 3 capital letters
    // matches: SH-001-M-SKY, SH-001-XL-WHI, DR-011-S-PIN      rejects: sh-001-m-sky, SH1-M-SKY, SKU-1
    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Z]{2,4}-\\d{3}-[A-Z0-9]{1,4}-[A-Z]{3}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // null / blank are @NotBlank's job, so each annotation reports exactly one problem
        if (value == null || value.isBlank()) {
            return true;
        }
        return SKU_PATTERN.matcher(value).matches();
    }
}
