package com.ssmth.dpis.common.validation;

import java.util.regex.Pattern;

import com.ssmth.dpis.common.annotation.ValidIndianMobileNoAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for 10-digit Indian mobile numbers.
 * <p>
 * Enforces:
 * <ul>
 *   <li>Exactly 10 digits starting with {@code 6-9} (no country/trunk code prefix).</li>
 *   <li>Optional single space or hyphen separator between the two 5-digit groups
 *       ({@code XXXXX XXXXX} or {@code XXXXX-XXXXX}).</li>
 *   <li>Rejects numbers where all 10 digits are identical (e.g., {@code 7777777777}).</li>
 * </ul>
 */
public class IndianMobileNoValidation implements ConstraintValidator<ValidIndianMobileNoAnnotation, String> {

	private static final Pattern INDIAN_MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{4}[ -]?[0-9]{5}$");
	private static final Pattern ALL_SAME_DIGITS_PATTERN = Pattern.compile("^([0-9])\\1{9}$");

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value);
	}

	/**
	 * Validates an Indian mobile number programmatically.
	 * Returns {@code false} for {@code null}, blank, malformed, or all-same-digit values.
	 */
	public static boolean isValid(String mobileNumber) {
		if (mobileNumber == null || mobileNumber.isBlank()) {
			return false;
		}
		String trimmed = mobileNumber.trim();
		if (!INDIAN_MOBILE_PATTERN.matcher(trimmed).matches()) {
			return false;
		}
		String digits = trimmed.replaceAll("[ -]", "");
		return !ALL_SAME_DIGITS_PATTERN.matcher(digits).matches();
	}

	/**
	 * Normalizes a valid Indian mobile number to its 10-digit form (stripping
	 * surrounding whitespace and space/hyphen separators).
	 * Returns {@code null} if the input is {@code null} or invalid.
	 */
	public static String normalize(String mobileNumber) {
		if (!isValid(mobileNumber)) {
			return null;
		}
		return mobileNumber.trim().replaceAll("[ -]", "");
	}
}
