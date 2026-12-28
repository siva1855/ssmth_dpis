package com.ssmth.dpis.educationjob.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.educationjob.dto.SSCPhotoDTO;
import com.ssmth.dpis.educationjob.repository.SSCPhotoRepository;

@Component
public class SSCPhotoValidator {

	public static final long MIN_FILE_SIZE_BYTES = 5L * 1024L; // 5 KB
	public static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L; // 5 MB

	private static final Pattern PHOTO_TITLE_PATTERN = Pattern.compile("^[A-Z0-9 ]{5,100}$");
	private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");
	private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "application/pdf");

	@Autowired
	private SSCPhotoRepository photoRepo;

	public List<String> validate(SSCPhotoDTO dto, MultipartFile file, String userId) {
		List<String> errors = new ArrayList<>();
		if (dto == null) {
			errors.add("Photo details cannot be empty.");
			return errors;
		}

		Long id = dto.getId() != null ? dto.getId() : dto.getPhotoId();
		boolean isNew = (id == null);

		// 1. Photo Title: A-Z, 0-9, SPACE only, min 5, max 100 & unique
		String title = dto.getTitle() == null ? "" : dto.getTitle().trim();
		if (!PHOTO_TITLE_PATTERN.matcher(title).matches()) {
			errors.add("Photo Title must contain only uppercase letters (A-Z), numbers (0-9), and spaces (5 to 100 characters).");
		} else {
			dto.setTitle(title);
			if (isDuplicateTitle(userId, title, id)) {
				errors.add("Photo Title '" + title + "' already exists. Duplicate Photo Title is not allowed.");
			}
		}

		// 2. Upload Photo file validation
		boolean hasFilename = (file != null && file.getOriginalFilename() != null
				&& !file.getOriginalFilename().isBlank());
		if (file == null || (!hasFilename && file.getSize() == 0)) {
			if (isNew) {
				errors.add("Please upload a photo file.");
			}
		} else {
			validateFile(file, errors);
		}

		return errors;
	}

	private boolean isDuplicateTitle(String userId, String title, Long currentId) {
		boolean hasUser = (userId != null && !userId.isBlank());
		if (currentId != null) {
			return hasUser
					? photoRepo.existsByAddedByAndTitleIgnoreCaseAndActiveFlgTrueAndIdNot(userId, title, currentId)
					: photoRepo.existsByTitleIgnoreCaseAndActiveFlgTrueAndIdNot(title, currentId);
		}
		return hasUser
				? photoRepo.existsByAddedByAndTitleIgnoreCaseAndActiveFlgTrue(userId, title)
				: photoRepo.existsByTitleIgnoreCaseAndActiveFlgTrue(title);
	}

	private void validateFile(MultipartFile file, List<String> errors) {
		long fileSize = file.getSize();

		// Zero KB check
		if (fileSize <= 0 || file.isEmpty()) {
			errors.add("Zero KB (empty) file is not allowed. Please upload a valid file between 5 KB and 5 MB.");
			return;
		}

		// Min size check (5 KB)
		if (fileSize < MIN_FILE_SIZE_BYTES) {
			errors.add("File size must be at least 5 KB.");
		}

		// Max size check (5 MB)
		if (fileSize > MAX_FILE_SIZE_BYTES) {
			errors.add("File size must not exceed 5 MB.");
		}

		// Format / extension check
		String originalName = file.getOriginalFilename();
		if (originalName == null || !originalName.contains(".")) {
			errors.add("File extension is required. Allowed formats: jpg, jpeg, png, pdf.");
		} else {
			String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
			if (!ALLOWED_EXTENSIONS.contains(extension)) {
				errors.add("Invalid file format '." + extension + "'. Allowed formats: jpg, jpeg, png, pdf.");
			}
		}

		// Content-Type check
		String contentType = file.getContentType();
		if (contentType != null && !contentType.isBlank()
				&& !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
			errors.add("Invalid file content type '" + contentType + "'. Allowed formats: jpg, jpeg, png, pdf.");
		}
	}
}
