package com.ssmth.dpis.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.ssmth.dpis.common.validation.AlphaNumericSpecialCharsValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Validates that a string contains only printable ASCII alphanumeric and special characters
 * ({@code \x21-\x7E}, no whitespace or control characters) and has a length within the
 * configured {@code [min, max]} range (inclusive).
 * <p>
 * Follows Jakarta Bean Validation conventions: {@code null} and blank values
 * are treated as valid; combine with {@code @NotBlank} when the field is required.
 */
@Documented
@Constraint(validatedBy = AlphaNumericSpecialCharsValidation.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCharSpecialAlphaNumericAnnotation {

	int min() default 1;

	int max() default Integer.MAX_VALUE;

	String message() default "Must contain only alphanumeric and special characters (no spaces) with length between {min} and {max}.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
