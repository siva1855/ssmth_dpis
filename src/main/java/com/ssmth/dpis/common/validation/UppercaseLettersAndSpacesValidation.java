package com.ssmth.dpis.common.validation;

import java.util.regex.Pattern;

import com.ssmth.dpis.common.annotation.ValidCharUppercaseLettersAndSpacesAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator ensuring a string contains only uppercase ASCII letters ({@code A-Z})
 * and spaces ({@code ' '}), with length within the dynamically specified
 * {@code [min, max]} bounds.
 */
public class UppercaseLettersAndSpacesValidation
		implements ConstraintValidator<ValidCharUppercaseLettersAndSpacesAnnotation, String> {

	private static final Pattern UPPERCASE_LETTERS_AND_SPACES_PATTERN = Pattern.compile("^[A-Z ]+$");

	private int min;
	private int max;

	@Override
	public void initialize(ValidCharUppercaseLettersAndSpacesAnnotation constraintAnnotation) {
		this.min = constraintAnnotation.min();
		this.max = constraintAnnotation.max();
		validateBounds(this.min, this.max);
	}

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value, this.min, this.max);
	}

	/**
	 * Validates programmatically that {@code value} contains only uppercase ASCII letters
	 * ({@code A-Z}) and spaces ({@code ' '}), with length in {@code [min, max]} (inclusive).
	 * Returns {@code false} for {@code null}, blank, invalid-character, or out-of-range values.
	 *
	 * @throws IllegalArgumentException if {@code min < 0} or {@code max < min}
	 */
	public static boolean isValid(String value, int min, int max) {
		validateBounds(min, max);
		if (value == null || value.isBlank()) {
			return false;
		}
		int length = value.length();
		if (length < min || length > max) {
			return false;
		}
		return UPPERCASE_LETTERS_AND_SPACES_PATTERN.matcher(value).matches();
	}

	private static void validateBounds(int min, int max) {
		if (min < 0) {
			throw new IllegalArgumentException("Minimum length cannot be negative: " + min);
		}
		if (max < min) {
			throw new IllegalArgumentException(
					"Maximum length (" + max + ") cannot be less than minimum length (" + min + ").");
		}
	}
}
