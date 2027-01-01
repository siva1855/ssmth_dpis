package com.ssmth.dpis.common.validation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

import com.ssmth.dpis.common.annotation.ValidDateOfBirthAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for Date of Birth strings in strict {@code DD-MM-YYYY} format.
 * <p>
 * Enforces:
 * <ul>
 *   <li>Exact {@code DD-MM-YYYY} format with two-digit day and month and four-digit year.</li>
 *   <li>Valid calendar date (strict resolution — rejects dates like {@code 29-02-2023} or {@code 31-04-2000}).</li>
 *   <li>Date between {@code 01-01-1947} and today (inclusive).</li>
 * </ul>
 */
public class DateOfBirthValidation implements ConstraintValidator<ValidDateOfBirthAnnotation, String> {

	public static final LocalDate MIN_DOB = LocalDate.of(1947, 1, 1);

	private static final Pattern DOB_FORMAT_PATTERN = Pattern.compile("^\\d{2}-\\d{2}-\\d{4}$");
	private static final DateTimeFormatter DOB_FORMATTER = DateTimeFormatter
			.ofPattern("dd-MM-uuuu")
			.withResolverStyle(ResolverStyle.STRICT);

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value);
	}

	/**
	 * Validates a date of birth string programmatically.
	 * Returns {@code false} for {@code null}, blank, malformed, invalid calendar dates,
	 * or dates outside {@code [01-01-1947, today]}.
	 */
	public static boolean isValid(String dob) {
		return parse(dob) != null;
	}

	/**
	 * Parses a valid {@code DD-MM-YYYY} date of birth string into a {@link LocalDate}.
	 * Returns {@code null} if the input is invalid or outside {@code [01-01-1947, today]}.
	 */
	public static LocalDate parse(String dob) {
		if (dob == null || dob.isBlank()) {
			return null;
		}
		String trimmed = dob.trim();
		if (!DOB_FORMAT_PATTERN.matcher(trimmed).matches()) {
			return null;
		}
		try {
			LocalDate date = LocalDate.parse(trimmed, DOB_FORMATTER);
			if (date.isBefore(MIN_DOB) || date.isAfter(LocalDate.now())) {
				return null;
			}
			return date;
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}
