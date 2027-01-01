package com.ssmth.dpis.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.ssmth.dpis.common.validation.AadharNoValidation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Validates that a string is a valid 12-digit Indian Aadhaar number
 * (starts with digits 2-9 and satisfies the UIDAI Verhoeff checksum).
 * <p>
 * Follows Jakarta Bean Validation conventions: {@code null} and blank values
 * are treated as valid; combine with {@code @NotBlank} when the field is required.
 */
@Documented
@Constraint(validatedBy = AadharNoValidation.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.METHOD, ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidAadharNoAnnotation {

	String message() default "Invalid Aadhaar number.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
