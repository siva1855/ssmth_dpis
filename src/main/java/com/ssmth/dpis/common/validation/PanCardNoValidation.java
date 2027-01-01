package com.ssmth.dpis.common.validation;

import java.util.Locale;
import java.util.regex.Pattern;

import com.ssmth.dpis.common.annotation.ValidPanCardNoAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for 10-character Indian PAN (Permanent Account Number) cards.
 * <p>
 * Enforces the Income Tax Department format:
 * <ul>
 *   <li>Positions 1-3: Uppercase letters ({@code A-Z})</li>
 *   <li>Position 4: Valid entity/holder code ({@code A, B, C, F, G, H, L, J, P, T})</li>
 *   <li>Position 5: Uppercase letter ({@code A-Z})</li>
 *   <li>Positions 6-9: 4 digits ({@code 0-9})</li>
 *   <li>Position 10: Uppercase check letter ({@code A-Z})</li>
 * </ul>
 * Input is trimmed and uppercased before matching.
 */
public class PanCardNoValidation implements ConstraintValidator<ValidPanCardNoAnnotation, String> {

	private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{3}[ABCFGHLJPT][A-Z][0-9]{4}[A-Z]$");

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value);
	}

	/**
	 * Validates an Indian PAN card number programmatically.
	 * Returns {@code false} for {@code null}, blank, or malformed values.
	 */
	public static boolean isValid(String panNumber) {
		if (panNumber == null || panNumber.isBlank()) {
			return false;
		}
		String normalized = panNumber.trim().toUpperCase(Locale.ROOT);
		return PAN_PATTERN.matcher(normalized).matches();
	}

	/**
	 * Normalizes a valid PAN card number by trimming whitespace and converting to uppercase.
	 * Returns {@code null} if the input is {@code null} or invalid.
	 */
	public static String normalize(String panNumber) {
		if (!isValid(panNumber)) {
			return null;
		}
		return panNumber.trim().toUpperCase(Locale.ROOT);
	}
}
