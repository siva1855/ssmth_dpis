package com.ssmth.dpis.educationjob.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.educationjob.dto.SSCCertificateDTO;
import com.ssmth.dpis.educationjob.entity.CertificateTypeMstEntity;
import com.ssmth.dpis.educationjob.repository.CertificateTypeMstRepository;
import com.ssmth.dpis.educationjob.repository.SSCCertificateRepository;

@Component
public class SSCCertificateValidator {

	public static final long MIN_FILE_SIZE_BYTES = 5L * 1024L; // 5 KB
	public static final long MAX_FILE_SIZE_BYTES = 5L * 1024L * 1024L; // 5 MB

	private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf");
	private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "application/pdf");

	@Autowired
	private SSCCertificateRepository certRepo;

	@Autowired
	private CertificateTypeMstRepository certTypeMstRepo;

	public List<String> validate(SSCCertificateDTO dto, MultipartFile file, String userId) {
		List<String> errors = new ArrayList<>();
		if (dto == null) {
			errors.add("Certificate details cannot be empty.");
			return errors;
		}

		Long id = dto.getId() != null ? dto.getId() : dto.getCertId();
		boolean isNew = (id == null);

		// 1. Certificate Type required & duplicate check
		String resolvedTypeName = resolveCertificateTypeName(dto);
		if (resolvedTypeName == null || resolvedTypeName.isBlank()) {
			errors.add("Please select a valid Certificate Type.");
		} else {
			dto.setCertificateTypeName(resolvedTypeName);
			if (isDuplicateCertificateType(userId, resolvedTypeName, id)) {
				errors.add("Certificate Type '" + resolvedTypeName
						+ "' is already uploaded. Duplicate Certificate Type is not allowed.");
			}
		}

		// 2. Upload Certificate file validation
		boolean hasFilename = (file != null && file.getOriginalFilename() != null
				&& !file.getOriginalFilename().isBlank());
		if (file == null || (!hasFilename && file.getSize() == 0)) {
			if (isNew) {
				errors.add("Please upload a certificate file.");
			}
		} else {
			validateFile(file, errors);
		}

		return errors;
	}

	private String resolveCertificateTypeName(SSCCertificateDTO dto) {
		if (dto.getCertificateTypeId() != null) {
			Optional<CertificateTypeMstEntity> certTypeOpt = certTypeMstRepo.findById(dto.getCertificateTypeId());
			if (certTypeOpt.isPresent()) {
				return certTypeOpt.get().getCertificateName();
			}
			return null;
		}
		if (dto.getCertificateTypeName() != null && !dto.getCertificateTypeName().isBlank()) {
			return dto.getCertificateTypeName().trim();
		}
		return null;
	}

	private boolean isDuplicateCertificateType(String userId, String certificateTypeName, Long currentId) {
		boolean hasUser = (userId != null && !userId.isBlank());
		if (currentId != null) {
			return hasUser
					? certRepo.existsByAddedByAndCertificateTypeNameIgnoreCaseAndActiveFlgTrueAndIdNot(userId,
							certificateTypeName, currentId)
					: certRepo.existsByCertificateTypeNameIgnoreCaseAndActiveFlgTrueAndIdNot(certificateTypeName,
							currentId);
		}
		return hasUser
				? certRepo.existsByAddedByAndCertificateTypeNameIgnoreCaseAndActiveFlgTrue(userId, certificateTypeName)
				: certRepo.existsByCertificateTypeNameIgnoreCaseAndActiveFlgTrue(certificateTypeName);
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
