package com.ssmth.dpis.common.validation;

import java.util.regex.Pattern;

import com.ssmth.dpis.common.annotation.ValidIndianPincodeAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for 6-digit Indian Postal Index Number (PIN) codes.
 * <p>
 * Enforces exactly 6 consecutive digits starting with {@code 1-9}
 * (postal zones 1-8 and 9 for APS), with no internal spaces.
 * Surrounding whitespace is trimmed before validation.
 */
public class IndianPincodeValidation implements ConstraintValidator<ValidIndianPincodeAnnotation, String> {

	private static final Pattern INDIAN_PINCODE_PATTERN = Pattern.compile("^[1-9][0-9]{5}$");

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value);
	}

	/**
	 * Validates an Indian PIN code programmatically.
	 * Returns {@code false} for {@code null}, empty/blank, or malformed values.
	 */
	public static boolean isValid(String pincode) {
		if (pincode == null || pincode.isBlank()) {
			return false;
		}
		return INDIAN_PINCODE_PATTERN.matcher(pincode.trim()).matches();
	}

	/**
	 * Normalizes a valid Indian PIN code by trimming surrounding whitespace.
	 * Returns {@code null} if the input is {@code null}, empty/blank, or invalid.
	 */
	public static String normalize(String pincode) {
		if (!isValid(pincode)) {
			return null;
		}
		return pincode.trim();
	}
}
