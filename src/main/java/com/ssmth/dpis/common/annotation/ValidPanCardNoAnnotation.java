package com.ssmth.dpis.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.ssmth.dpis.common.validation.PanCardNoValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Validates that a string is a valid 10-character Indian PAN card number
 * matching {@code ^[A-Z]{3}[ABCFGHLJPT][A-Z][0-9]{4}[A-Z]$} (case-insensitive).
 * <p>
 * Follows Jakarta Bean Validation conventions: {@code null} and blank values
 * are treated as valid; combine with {@code @NotBlank} when the field is required.
 */
@Documented
@Constraint(validatedBy = PanCardNoValidation.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPanCardNoAnnotation {

	String message() default "Invalid PAN card number.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
