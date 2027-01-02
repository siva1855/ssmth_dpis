package com.ssmth.dpis.common.validation;

import java.util.Locale;
import java.util.regex.Pattern;

import com.ssmth.dpis.common.annotation.ValidEmailAnnotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validator for email addresses.
 * <p>
 * Enforces:
 * <ul>
 *   <li>Maximum total length of 254 characters (RFC 5321).</li>
 *   <li>Exactly one {@code @} separating local and domain parts.</li>
 *   <li>Local part: 1–64 characters matching {@code [A-Za-z0-9._%+-]},
 *       cannot start/end with {@code .} or contain consecutive dots ({@code ..}).</li>
 *   <li>Domain part: 1–253 characters with dot-separated labels (at least one dot),
 *       each label 1–63 characters of {@code [A-Za-z0-9-]} not starting or ending with {@code -},
 *       and a final TLD label of at least 2 ASCII letters.</li>
 * </ul>
 */
public class EmailValidation implements ConstraintValidator<ValidEmailAnnotation, String> {

	private static final int MAX_EMAIL_LENGTH = 254;
	private static final int MAX_LOCAL_LENGTH = 64;
	private static final int MAX_DOMAIN_LENGTH = 253;
	private static final int MAX_LABEL_LENGTH = 63;

	private static final Pattern LOCAL_PART_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+$");
	private static final Pattern DOMAIN_LABEL_PATTERN = Pattern.compile("^[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?$");
	private static final Pattern TLD_PATTERN = Pattern.compile("^[A-Za-z]{2,}$");

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.isBlank()) {
			return true;
		}
		return isValid(value);
	}

	/**
	 * Validates an email address programmatically.
	 * Returns {@code false} for {@code null}, blank, or malformed values.
	 */
	public static boolean isValid(String email) {
		if (email == null || email.isBlank()) {
			return false;
		}

		String trimmed = email.trim();
		if (trimmed.length() > MAX_EMAIL_LENGTH) {
			return false;
		}

		int atIndex = trimmed.indexOf('@');
		if (atIndex <= 0 || atIndex != trimmed.lastIndexOf('@') || atIndex == trimmed.length() - 1) {
			return false;
		}

		String localPart = trimmed.substring(0, atIndex);
		String domainPart = trimmed.substring(atIndex + 1);

		if (!isValidLocalPart(localPart) || !isValidDomainPart(domainPart)) {
			return false;
		}

		return true;
	}

	/**
	 * Normalizes a valid email address by trimming surrounding whitespace
	 * and converting to lowercase.
	 * Returns {@code null} if the input is {@code null} or invalid.
	 */
	public static String normalize(String email) {
		if (!isValid(email)) {
			return null;
		}
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private static boolean isValidLocalPart(String localPart) {
		if (localPart.isEmpty() || localPart.length() > MAX_LOCAL_LENGTH) {
			return false;
		}
		if (localPart.startsWith(".") || localPart.endsWith(".") || localPart.contains("..")) {
			return false;
		}
		return LOCAL_PART_PATTERN.matcher(localPart).matches();
	}

	private static boolean isValidDomainPart(String domainPart) {
		if (domainPart.isEmpty() || domainPart.length() > MAX_DOMAIN_LENGTH) {
			return false;
		}
		if (domainPart.startsWith(".") || domainPart.endsWith(".") || domainPart.contains("..")) {
			return false;
		}

		String[] labels = domainPart.split("\\.", -1);
		if (labels.length < 2) {
			return false;
		}

		for (String label : labels) {
			if (label.isEmpty() || label.length() > MAX_LABEL_LENGTH) {
				return false;
			}
			if (!DOMAIN_LABEL_PATTERN.matcher(label).matches()) {
				return false;
			}
		}

		String tld = labels[labels.length - 1];
		return TLD_PATTERN.matcher(tld).matches();
	}
}
