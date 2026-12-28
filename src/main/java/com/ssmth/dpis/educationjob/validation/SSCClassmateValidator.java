package com.ssmth.dpis.educationjob.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ssmth.dpis.educationjob.dto.SSCClassmateDTO;
import com.ssmth.dpis.educationjob.repository.SSCClassmateRepository;

@Component
public class SSCClassmateValidator {

	private static final Pattern HALL_TICKET_PATTERN = Pattern.compile("^[0-9]{6,10}$");
	private static final Pattern UPPERCASE_SPACES_5_100 = Pattern.compile("^[A-Z ]{5,100}$");
	private static final Pattern INDIAN_MOBILE_PATTERN = Pattern.compile("^[6-9][0-9]{9}$");
	private static final Pattern UPPERCASE_LETTERS_ONLY = Pattern.compile("^[A-Z]+$");
	private static final Pattern ADDRESS_PATTERN = Pattern.compile("^[A-Z0-9 .,-]{5,100}$");

	private static final Set<String> ALLOWED_GENDERS = Set.of("MALE", "FEMALE", "OTHER");

	@Autowired
	private SSCClassmateRepository classmateRepo;

	public List<String> validate(SSCClassmateDTO dto, String userId) {
		List<String> errors = new ArrayList<>();
		if (dto == null) {
			errors.add("Classmate details cannot be empty.");
			return errors;
		}

		Long id = dto.getId() != null ? dto.getId() : dto.getCmId();

		// 1. Classmate Hall Ticket No: numbers only, min 6 to max 10 digits
		String htNo = normalize(dto.getHallTicketNo());
		if (!HALL_TICKET_PATTERN.matcher(htNo).matches()) {
			errors.add("Classmate Hall Ticket No must contain only numbers (6 to 10 digits).");
		} else {
			dto.setHallTicketNo(htNo);
		}

		// 2. Name: uppercase letters and spaces only, min 5, max 100
		String name = normalize(dto.getName());
		boolean validName = UPPERCASE_SPACES_5_100.matcher(name).matches();
		if (!validName) {
			errors.add("Name must contain only uppercase letters and spaces (5 to 100 characters).");
		} else {
			dto.setName(name);
		}

		// 3. Mobile Number: Indian mobile number (10 digits starting with 6, 7, 8, or 9)
		String mobile = normalize(dto.getMobile());
		boolean validMobile = INDIAN_MOBILE_PATTERN.matcher(mobile).matches();
		if (!validMobile) {
			errors.add("Mobile Number must be a valid 10-digit Indian number starting with 6, 7, 8, or 9.");
		} else {
			dto.setMobile(mobile);
		}

		// 4. Duplicate check for Name + Mobile Number combination
		if (validName && validMobile && isDuplicateNameAndMobile(userId, name, mobile, id)) {
			errors.add("A classmate with Name '" + name + "' and Mobile Number '" + mobile
					+ "' already exists. Duplicate combination is not allowed.");
		}

		// 5. Gender: uppercase letters only, allowed dropdown values
		String gender = normalize(dto.getGender());
		if (!UPPERCASE_LETTERS_ONLY.matcher(gender).matches() || !ALLOWED_GENDERS.contains(gender)) {
			errors.add("Please select a valid Gender in uppercase (MALE, FEMALE, or OTHER).");
		} else {
			dto.setGender(gender);
		}

		// 6. Present Occupation: uppercase letters and spaces only, min 5, max 100
		String occupation = normalize(dto.getPresentOccupation());
		if (!UPPERCASE_SPACES_5_100.matcher(occupation).matches()) {
			errors.add("Present Occupation must contain only uppercase letters and spaces (5 to 100 characters).");
		} else {
			dto.setPresentOccupation(occupation);
		}

		// 7. Is Alive?: required (dropdown values YES / NO bound to Boolean)
		if (dto.getIsAlive() == null) {
			errors.add("Please select a valid option for Is Alive? (YES or NO).");
		}

		// 8. Present Communication Address: A-Z, 0-9, SPACE, ., -, , and min 5, max 100
		String address = normalize(dto.getPresentCommAdrs());
		if (!ADDRESS_PATTERN.matcher(address).matches()) {
			errors.add(
					"Present Communication Address must contain only uppercase letters, numbers, spaces, dots, hyphens, and commas (5 to 100 characters).");
		} else {
			dto.setPresentCommAdrs(address);
		}

		return errors;
	}

	private boolean isDuplicateNameAndMobile(String userId, String name, String mobile, Long currentId) {
		boolean hasUser = (userId != null && !userId.isBlank());
		if (currentId != null) {
			return hasUser
					? classmateRepo.existsByAddedByAndNameIgnoreCaseAndMobileAndActiveFlgTrueAndIdNot(userId, name,
							mobile, currentId)
					: classmateRepo.existsByNameIgnoreCaseAndMobileAndActiveFlgTrueAndIdNot(name, mobile, currentId);
		}
		return hasUser
				? classmateRepo.existsByAddedByAndNameIgnoreCaseAndMobileAndActiveFlgTrue(userId, name, mobile)
				: classmateRepo.existsByNameIgnoreCaseAndMobileAndActiveFlgTrue(name, mobile);
	}

	private String normalize(String value) {
		return value == null ? "" : value.trim();
	}
}
