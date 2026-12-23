package com.ecommerce.fashion_store.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Custom constraint for a BUSINESS RULE: every variant SKU must follow the store's format,
// e.g. SH-001-M-SKY = category code (SH) - product number (001) - size (M) - colour code (SKY).
@Documented
@Constraint(validatedBy = SkuValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSku {

    String message() default "SKU must look like SH-001-M-SKY (category code, 3-digit product number, size, 3-letter colour code)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
