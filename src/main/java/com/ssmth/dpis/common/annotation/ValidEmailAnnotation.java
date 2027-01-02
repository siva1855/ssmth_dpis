package com.ssmth.dpis.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.ssmth.dpis.common.validation.EmailValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Validates that a string is a syntactically valid email address
 * (RFC 5321/1035 length limits, valid local and domain parts, and a
 * letter-only top-level domain of at least 2 characters).
 * <p>
 * Follows Jakarta Bean Validation conventions: {@code null} and blank values
 * are treated as valid; combine with {@code @NotBlank} when the field is required.
 */
@Documented
@Constraint(validatedBy = EmailValidation.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmailAnnotation {

	String message() default "Invalid email address.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
