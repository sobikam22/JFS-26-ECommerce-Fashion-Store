package com.ecommerce.fashion_store.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkuValidatorTest {

    private final SkuValidator validator = new SkuValidator();

    @ParameterizedTest
    @ValueSource(strings = {"SH-001-M-SKY", "SH-001-XL-WHI", "DR-011-S-PIN", "KU-010-M-TEA"})
    void acceptsTheStoreFormat(String sku) {
        assertTrue(validator.isValid(sku, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"sh-001-m-sky", "SKU-1", "SH-01-M-SKY", "SH-001-M", "SH-001-M-SKYY", "SH 001 M SKY"})
    void rejectsOtherFormats(String sku) {
        assertFalse(validator.isValid(sku, null));
    }

    @Test
    void leavesNullAndBlankToNotBlank() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("  ", null));
    }
}
