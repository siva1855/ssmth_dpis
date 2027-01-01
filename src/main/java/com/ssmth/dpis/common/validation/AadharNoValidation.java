package com.ssmth.dpis.common.validation;

import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ssmth.dpis.common.annotation.ValidAadharNoAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for 12-digit Indian Aadhaar numbers.
 * <p>
 * Enforces:
 * <ul>
 *   <li>Format: 12 digits starting with {@code 2-9}, optionally grouped as
 *       {@code XXXX XXXX XXXX} or {@code XXXX-XXXX-XXXX}.</li>
 *   <li>Checksum: UIDAI Verhoeff algorithm.</li>
 * </ul>
 */
public class AadharNoValidation implements ConstraintValidator<ValidAadharNoAnnotation, String> {
	
	private static final Logger logger = LoggerFactory.getLogger(AadharNoValidation.class);

	private static final Pattern AADHAR_FORMAT_PATTERN = Pattern.compile("^[2-9][0-9]{3}([ -]?[0-9]{4}){2}$");
	private static final Pattern AADHAR_DIGITS_PATTERN = Pattern.compile("^[2-9][0-9]{11}$");

	// Verhoeff dihedral group D5 multiplication table
	private static final int[][] VERHOEFF_D = {
			{ 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 },
			{ 1, 2, 3, 4, 0, 6, 7, 8, 9, 5 },
			{ 2, 3, 4, 0, 1, 7, 8, 9, 5, 6 },
			{ 3, 4, 0, 1, 2, 8, 9, 5, 6, 7 },
			{ 4, 0, 1, 2, 3, 9, 5, 6, 7, 8 },
			{ 5, 9, 8, 7, 6, 0, 4, 3, 2, 1 },
			{ 6, 5, 9, 8, 7, 1, 0, 4, 3, 2 },
			{ 7, 6, 5, 9, 8, 2, 1, 0, 4, 3 },
			{ 8, 7, 6, 5, 9, 3, 2, 1, 0, 4 },
			{ 9, 8, 7, 6, 5, 4, 3, 2, 1, 0 }
	};

	// Verhoeff permutation table
	private static final int[][] VERHOEFF_P = {
			{ 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 },
			{ 1, 5, 7, 6, 2, 8, 3, 0, 9, 4 },
			{ 5, 8, 0, 3, 7, 9, 6, 1, 4, 2 },
			{ 8, 9, 1, 6, 0, 4, 3, 5, 2, 7 },
			{ 9, 4, 5, 3, 1, 2, 6, 8, 7, 0 },
			{ 4, 2, 8, 6, 5, 7, 3, 9, 0, 1 },
			{ 2, 7, 9, 3, 8, 0, 6, 4, 1, 5 },
			{ 7, 0, 4, 6, 9, 1, 3, 2, 5, 8 }
	};

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value);
	}

	/**
	 * Validates an Aadhaar number programmatically.
	 * Returns {@code false} for {@code null}, blank, malformed, or checksum-invalid values.
	 */
	public static boolean isValid(String aadharNumber) {
		logger.info("========AadharNoValidation - isValid() is valid started {}");
		if (aadharNumber == null || aadharNumber.isBlank()) {
			return false;
		}
		String trimmed = aadharNumber.trim();
		if (!AADHAR_FORMAT_PATTERN.matcher(trimmed).matches()) {
			return false;
		}
		String normalized = normalize(trimmed);
		return AADHAR_DIGITS_PATTERN.matcher(normalized).matches() && isValidVerhoeffChecksum(normalized);
	}

	/**
	 * Strips surrounding whitespace and internal space/hyphen separators from an Aadhaar number.
	 * Returns {@code null} if the input is {@code null}.
	 */
	public static String normalize(String aadharNumber) {
		if (aadharNumber == null) {
			return null;
		}
		return aadharNumber.trim().replaceAll("[ -]", "");
	}

	/**
	 * Verifies the UIDAI Verhoeff checksum for a digit-only string.
	 */
	public static boolean isValidVerhoeffChecksum(String digits) {
		if (digits == null || digits.isEmpty()) {
			return false;
		}
		int checksum = 0;
		int position = 0;
		for (int i = digits.length() - 1; i >= 0; i--) {
			int digit = digits.charAt(i) - '0';
			if (digit < 0 || digit > 9) {
				return false;
			}
			checksum = VERHOEFF_D[checksum][VERHOEFF_P[position % 8][digit]];
			position++;
		}
		return checksum == 0;
	}
	
	
	/*public static void main(String[] args) {
		boolean res=AadharNumberValidator.isValid("638544460571");
		logger.info("========AadharNoValidation is valid return true OR not valid return false --- {}",res);
	}*/
}
