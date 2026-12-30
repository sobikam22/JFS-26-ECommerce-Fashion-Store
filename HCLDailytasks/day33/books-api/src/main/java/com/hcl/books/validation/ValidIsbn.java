package com.hcl.books.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// A CUSTOM constraint: put @ValidIsbn on a field and it must contain a real ISBN-10 or ISBN-13.
// 1) this annotation  2) the validator class named in validatedBy  3) use it on a DTO field.
@Documented
@Constraint(validatedBy = IsbnValidator.class)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIsbn {

    // These three attributes are REQUIRED by Bean Validation for every constraint annotation.
    String message() default "Invalid ISBN: must be a valid ISBN-10 or ISBN-13 (the check digit is wrong)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
