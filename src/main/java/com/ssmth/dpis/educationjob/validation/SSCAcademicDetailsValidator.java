package com.ssmth.dpis.educationjob.validation;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.ssmth.dpis.educationjob.dto.SSCAcademicDetailsDTO;

@Component
public class SSCAcademicDetailsValidator {

	private static final int MIN_YEAR = 1947;
	private static final LocalDate MIN_DOB = LocalDate.of(MIN_YEAR, 1, 1);

	private static final Pattern UPPERCASE_SPACES_5_100 = Pattern.compile("^[A-Z ]{5,100}$");
	private static final Pattern UPPERCASE_SPACES_DOTS_COMMA_5_100 = Pattern.compile("^[A-Z .,]{5,100}$");
	private static final Pattern SCHOOL_ADDRESS_PATTERN = Pattern.compile("^[A-Z0-9 .,-]{5,100}$");
	private static final Pattern HALL_TICKET_PATTERN = Pattern.compile("^[0-9]{6,10}$");
	private static final Pattern THREE_DIGIT_NO_LEADING_ZERO = Pattern.compile("^[1-9][0-9]{2}$");
	private static final Pattern BATCH_YEAR_PATTERN = Pattern.compile("^(\\d{4})-(\\d{4})$");

	private static final Set<String> ALLOWED_GENDERS = Set.of("MALE", "FEMALE", "OTHER");
	private static final Set<String> ALLOWED_PASS_TYPES = Set.of("REGULAR", "SUPPLEMENTARY");
	private static final Set<String> ALLOWED_DIVISIONS = Set.of("FIRST", "SECOND", "THIRD", "FAIL");
	private static final List<String> MONTHS = Arrays.asList(
			"JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
			"JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER");

	public List<String> validate(SSCAcademicDetailsDTO dto) {
		List<String> errors = new ArrayList<>();
		if (dto == null) {
			errors.add("Academic details cannot be empty.");
			return errors;
		}

		// Candidate Name: uppercase letters & spaces only, min 5, max 100
		String candName = normalize(dto.getCandidateName());
		if (!UPPERCASE_SPACES_5_100.matcher(candName).matches()) {
			errors.add("Candidate Name must contain only uppercase letters and spaces (5 to 100 characters).");
		} else {
			dto.setCandidateName(candName);
		}

		// Father's Name: uppercase letters & spaces only, min 5, max 100
		String fatherName = normalize(dto.getCandidateFatherName());
		if (!UPPERCASE_SPACES_5_100.matcher(fatherName).matches()) {
			errors.add("Father's Name must contain only uppercase letters and spaces (5 to 100 characters).");
		} else {
			dto.setCandidateFatherName(fatherName);
		}

		// Mother's Name: uppercase letters & spaces only, min 5, max 100
		String motherName = normalize(dto.getCandidateMotherName());
		if (!UPPERCASE_SPACES_5_100.matcher(motherName).matches()) {
			errors.add("Mother's Name must contain only uppercase letters and spaces (5 to 100 characters).");
		} else {
			dto.setCandidateMotherName(motherName);
		}

		// Gender: uppercase allowed values
		String gender = normalizeUpper(dto.getGender());
		if (!ALLOWED_GENDERS.contains(gender)) {
			errors.add("Please select a valid Gender (MALE, FEMALE, or OTHER).");
		} else {
			dto.setGender(gender);
		}

		// Date of Birth: 1947-01-01 to today
		LocalDate today = LocalDate.now();
		if (dto.getDateOfBirth() == null || dto.getDateOfBirth().isBlank()) {
			errors.add("Date of Birth is required.");
		} else {
			try {
				LocalDate dob = LocalDate.parse(dto.getDateOfBirth().trim(), DateTimeFormatter.ISO_LOCAL_DATE);
				if (dob.isBefore(MIN_DOB) || dob.isAfter(today)) {
					errors.add("Date of Birth must be between 01-01-1947 and today.");
				}
			} catch (DateTimeParseException e) {
				errors.add("Date of Birth must be in valid YYYY-MM-DD format.");
			}
		}

		// SSC Passed Examination: Month-Year, 1947 to current year, not future
		if (dto.getSscPassedExamination() == null || dto.getSscPassedExamination().isBlank()) {
			errors.add("SSC Passed Examination (Month and Year) is required.");
		} else {
			String[] parts = dto.getSscPassedExamination().trim().split("[-\\s]+");
			if (parts.length != 2) {
				errors.add("SSC Passed Examination must include both Month and Year.");
			} else {
				int monthIdx = MONTHS.indexOf(parts[0].toUpperCase());
				if (monthIdx < 0) {
					errors.add("Invalid month in SSC Passed Examination.");
				} else {
					try {
						int year = Integer.parseInt(parts[1]);
						YearMonth selectedYm = YearMonth.of(year, monthIdx + 1);
						YearMonth currentYm = YearMonth.now();
						if (year < MIN_YEAR || selectedYm.isAfter(currentYm)) {
							errors.add("SSC Passed Examination must be between January 1947 and the current month.");
						}
					} catch (NumberFormatException e) {
						errors.add("Invalid year in SSC Passed Examination.");
					}
				}
			}
		}

		// Hall Ticket Number: numbers only, min 6, max 10
		String htNo = normalize(dto.getHallTicketNo());
		if (!HALL_TICKET_PATTERN.matcher(htNo).matches()) {
			errors.add("Hall Ticket Number must contain only digits (6 to 10 digits).");
		} else {
			dto.setHallTicketNo(htNo);
		}

		// Batch Year: 1947-1948 .. up to current year
		String batchYear = normalize(dto.getBatchYear());
		var batchMatcher = BATCH_YEAR_PATTERN.matcher(batchYear);
		if (!batchMatcher.matches()) {
			errors.add("Please select a valid SSC Batch Year.");
		} else {
			int startYear = Integer.parseInt(batchMatcher.group(1));
			int endYear = Integer.parseInt(batchMatcher.group(2));
			if (startYear < MIN_YEAR || endYear != startYear + 1 || endYear > today.getYear()) {
				errors.add("SSC Batch Year must be between 1947-1948 and " + (today.getYear() - 1) + "-" + today.getYear() + ".");
			} else {
				dto.setBatchYear(batchYear);
			}
		}

		// Pass Type: uppercase allowed values
		String passType = normalizeUpper(dto.getPassType());
		if (!ALLOWED_PASS_TYPES.contains(passType)) {
			errors.add("Please select a valid Pass Type (REGULAR or SUPPLEMENTARY).");
		} else {
			dto.setPassType(passType);
		}

		// Division: uppercase allowed values
		String division = normalizeUpper(dto.getDivision());
		if (!ALLOWED_DIVISIONS.contains(division)) {
			errors.add("Please select a valid Division.");
		} else {
			dto.setDivision(division);
		}

		// School Name: uppercase letters, spaces, dots, commas only, min 5, max 100
		String schoolName = normalize(dto.getSchoolName());
		if (!UPPERCASE_SPACES_DOTS_COMMA_5_100.matcher(schoolName).matches()) {
			errors.add("School Name must contain only uppercase letters, spaces, dots, and commas (5 to 100 characters).");
		} else {
			dto.setSchoolName(schoolName);
		}

		// School Address: uppercase letters, numbers, spaces, dots, hyphens, commas only, min 5, max 100
		String schoolAddress = normalize(dto.getSchoolAddress());
		if (!SCHOOL_ADDRESS_PATTERN.matcher(schoolAddress).matches()) {
			errors.add("School Address must contain only uppercase letters, numbers, spaces, dots, hyphens, and commas (5 to 100 characters).");
		} else {
			dto.setSchoolAddress(schoolAddress);
		}

		// Total Marks: 3 digits, no leading zero (100-999)
		if (dto.getTotalMarks() == null
				|| !THREE_DIGIT_NO_LEADING_ZERO.matcher(String.valueOf(dto.getTotalMarks())).matches()) {
			errors.add("Total Marks must be a 3-digit number without a leading zero (100 to 999).");
		}

		// Obtained Marks: 3 digits, no leading zero (100-999) and <= Total Marks
		if (dto.getObtainedMarks() == null
				|| !THREE_DIGIT_NO_LEADING_ZERO.matcher(String.valueOf(dto.getObtainedMarks())).matches()) {
			errors.add("Obtained Marks must be a 3-digit number without a leading zero (100 to 999).");
		} else if (dto.getTotalMarks() != null && dto.getObtainedMarks() > dto.getTotalMarks()) {
			errors.add("Obtained Marks cannot exceed Total Marks.");
		}

		return errors;
	}

	private String normalize(String value) {
		return value == null ? "" : value.trim();
	}

	private String normalizeUpper(String value) {
		return value == null ? "" : value.trim().toUpperCase();
	}
}
