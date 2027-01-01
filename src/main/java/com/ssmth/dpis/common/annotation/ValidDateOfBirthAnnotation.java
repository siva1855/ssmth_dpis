package com.ssmth.dpis.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.ssmth.dpis.common.validation.DateOfBirthValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Validates that a string is a valid date of birth in strict {@code DD-MM-YYYY} format,
 * between {@code 01-01-1947} and today (no future dates).
 * <p>
 * Follows Jakarta Bean Validation conventions: {@code null} and blank values
 * are treated as valid; combine with {@code @NotBlank} when the field is required.
 */
@Documented
@Constraint(validatedBy = DateOfBirthValidation.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDateOfBirthAnnotation {

	String message() default "Invalid Date of Birth. Use DD-MM-YYYY format (between 15-01-1947 and today).";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
