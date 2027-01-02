package com.ssmth.dpis.user.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.common.entity.UsersMstEntity;
import com.ssmth.dpis.common.exception.FileHandlingException;
import com.ssmth.dpis.common.filehandling.FileDeleteController;
import com.ssmth.dpis.common.filehandling.FilePreviewController;
import com.ssmth.dpis.common.filehandling.FileUploadController;
import com.ssmth.dpis.common.repository.UsersMstRepository;
import com.ssmth.dpis.common.util.CommonUtils;
import com.ssmth.dpis.user.entity.UserProfileEntity;
import com.ssmth.dpis.user.model.UserProfileFormModel;
import com.ssmth.dpis.user.repository.UserProfileRepository;

@Service
public class UserProfileService {

	private static final Logger logger = LoggerFactory.getLogger(UserProfileService.class);
	private static final DateTimeFormatter DOB_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
	private static final Set<String> ALLOWED_PHOTO_EXTENSIONS = Set.of("jpg", "jpeg", "png");
	private static final Set<String> ALLOWED_PHOTO_CONTENT_TYPES = Set.of("image/jpeg", "image/png");
	private static final long MAX_PHOTO_SIZE_BYTES = 2L * 1024 * 1024; // 2 MB

	@Autowired
	private UsersMstRepository usersMstRepo;

	@Autowired
	private UserProfileRepository userProfileRepo;

	@Autowired
	private FileUploadController fileUploadController;

	@Autowired
	private FilePreviewController filePreviewController;

	@Autowired
	private FileDeleteController fileDeleteController;

	public UserProfileFormModel getUserProfile(String userName) {
		UsersMstEntity user = requireActiveUser(userName);
		Optional<UserProfileEntity> profileOpt = userProfileRepo.findByUserName(userName);

		UserProfileFormModel form = new UserProfileFormModel();
		populateAccountMetadata(form, user);
		form.setDisplayUserName(user.getDisplayUserName());
		form.setMobileNo(user.getMobileNo() != null ? String.valueOf(user.getMobileNo()) : "");

		profileOpt.ifPresent(profile -> {
			form.setEmail(profile.getEmail());
			form.setSecondaryMobileNo(profile.getSecondaryMobileNo());
			form.setDateOfBirth(profile.getDateOfBirth() != null ? profile.getDateOfBirth().format(DOB_FORMATTER) : "");
			form.setGender(profile.getGender());
			form.setMaritalStatus(profile.getMaritalStatus());
			form.setHighestEducationQualification(profile.getHighestEducationQualification());
			form.setAddress(profile.getAddress());
			form.setMandal(profile.getMandal());
			form.setCity(profile.getCity());
			form.setState(profile.getState());
			form.setPincode(profile.getPincode());
			form.setSameAsPresentAddress(Boolean.TRUE.equals(profile.getSameAsPresentAddress()));
			form.setPermanentAddress(profile.getPermanentAddress());
			form.setPermanentMandal(profile.getPermanentMandal());
			form.setPermanentCity(profile.getPermanentCity());
			form.setPermanentState(profile.getPermanentState());
			form.setPermanentPincode(profile.getPermanentPincode());
			form.setAadharNo(profile.getAadharNo());
			form.setPanNo(profile.getPanNo());
			form.setExistingPhotoPath(profile.getProfilePhotoPath());
			if (profile.getProfilePhotoPath() != null && !profile.getProfilePhotoPath().isBlank()) {
				form.setProfilePhotoPreviewUrl(filePreviewController.toPreviewUrl(profile.getProfilePhotoPath()));
			}
			form.setUpdatedDate(profile.getUpdatedDate());
			form.setUpdatedBy(profile.getUpdatedBy());
		});

		return form;
	}

	/**
	 * Populates read-only account metadata and current photo preview URL back into
	 * the form model (used when re-rendering the view after validation errors).
	 */
	public void populateReadOnlyFields(String userName, UserProfileFormModel form) {
		UsersMstEntity user = requireActiveUser(userName);
		populateAccountMetadata(form, user);
		userProfileRepo.findByUserName(userName).ifPresent(profile -> {
			form.setExistingPhotoPath(profile.getProfilePhotoPath());
			if (profile.getProfilePhotoPath() != null && !profile.getProfilePhotoPath().isBlank()) {
				form.setProfilePhotoPreviewUrl(filePreviewController.toPreviewUrl(profile.getProfilePhotoPath()));
			}
			form.setUpdatedDate(profile.getUpdatedDate());
			form.setUpdatedBy(profile.getUpdatedBy());
		});
	}

	@Transactional
	public String saveOrUpdateProfile(String userName, UserProfileFormModel form, MultipartFile profilePhoto) {
		UsersMstEntity user = requireActiveUser(userName);

		// Sync display name and mobile number back to dpis_adm_users_mst
		String cleanedDisplayName = trimToNull(form.getDisplayUserName());
		if (cleanedDisplayName != null) {
			user.setDisplayUserName(cleanedDisplayName);
		}
		String cleanedMobile = trimToNull(form.getMobileNo());
		user.setMobileNo(cleanedMobile != null ? Long.valueOf(cleanedMobile) : null);
		usersMstRepo.save(user);

		LocalDateTime now = LocalDateTime.now();
		UserProfileEntity profile = userProfileRepo.findByUserName(userName).orElseGet(() -> {
			UserProfileEntity created = new UserProfileEntity();
			created.setUserId(user.getUserId());
			created.setUserName(user.getUserName());
			created.setCreatedDate(now);
			return created;
		});

		profile.setEmail(trimToNull(form.getEmail()));
		profile.setSecondaryMobileNo(trimToNull(form.getSecondaryMobileNo()));
		String cleanedDob = trimToNull(form.getDateOfBirth());
		profile.setDateOfBirth(cleanedDob != null ? LocalDate.parse(cleanedDob, DOB_FORMATTER) : null);
		profile.setGender(trimToNull(form.getGender()));
		profile.setMaritalStatus(trimToNull(form.getMaritalStatus()));
		profile.setHighestEducationQualification(trimToNull(form.getHighestEducationQualification()));
		profile.setAddress(trimToNull(form.getAddress()));
		profile.setMandal(trimToNull(form.getMandal()));
		profile.setCity(trimToNull(form.getCity()));
		profile.setState(trimToNull(form.getState()));
		profile.setPincode(trimToNull(form.getPincode()));
		boolean sameAsPresent = Boolean.TRUE.equals(form.getSameAsPresentAddress());
		profile.setSameAsPresentAddress(sameAsPresent);
		if (sameAsPresent) {
			profile.setPermanentAddress(profile.getAddress());
			profile.setPermanentMandal(profile.getMandal());
			profile.setPermanentCity(profile.getCity());
			profile.setPermanentState(profile.getState());
			profile.setPermanentPincode(profile.getPincode());
		} else {
			profile.setPermanentAddress(trimToNull(form.getPermanentAddress()));
			profile.setPermanentMandal(trimToNull(form.getPermanentMandal()));
			profile.setPermanentCity(trimToNull(form.getPermanentCity()));
			profile.setPermanentState(trimToNull(form.getPermanentState()));
			profile.setPermanentPincode(trimToNull(form.getPermanentPincode()));
		}
		profile.setAadharNo(trimToNull(form.getAadharNo()));
		String cleanedPan = trimToNull(form.getPanNo());
		profile.setPanNo(cleanedPan != null ? cleanedPan.toUpperCase(Locale.ROOT) : null);

		if (profilePhoto != null && !profilePhoto.isEmpty()) {
			validateProfilePhoto(profilePhoto);
			String oldPhotoPath = profile.getProfilePhotoPath();
			String uploadedPath = fileUploadController.uploadFile(profilePhoto, "user_profiles/" + user.getUserId(),
					"profile");
			profile.setProfilePhotoPath(uploadedPath);
			if (oldPhotoPath != null && !oldPhotoPath.isBlank() && !oldPhotoPath.equals(uploadedPath)) {
				fileDeleteController.deletePhysicalFile(oldPhotoPath);
			}
		}

		profile.setUpdatedDate(now);
		profile.setUpdatedBy(userName);
		profile.setUpdatedIp(CommonUtils.getClientIpAddress());
		userProfileRepo.save(profile);

		logger.info("User profile updated successfully for user: {}", userName);
		return user.getDisplayUserName();
	}

	@Transactional
	public boolean removeProfilePhoto(String userName) {
		requireActiveUser(userName);
		Optional<UserProfileEntity> profileOpt = userProfileRepo.findByUserName(userName);
		if (profileOpt.isEmpty()) {
			return false;
		}

		UserProfileEntity profile = profileOpt.get();
		String existingPath = profile.getProfilePhotoPath();
		if (existingPath == null || existingPath.isBlank()) {
			return false;
		}

		fileDeleteController.deletePhysicalFile(existingPath);
		profile.setProfilePhotoPath(null);
		profile.setUpdatedDate(LocalDateTime.now());
		profile.setUpdatedBy(userName);
		profile.setUpdatedIp(CommonUtils.getClientIpAddress());
		userProfileRepo.save(profile);

		logger.info("Profile photo removed for user: {}", userName);
		return true;
	}

	private UsersMstEntity requireActiveUser(String userName) {
		if (userName == null || userName.isBlank()) {
			throw new IllegalStateException("Authenticated user not found in session.");
		}
		UsersMstEntity user = usersMstRepo.findByUserNameAndIsActive(userName, true);
		if (user == null) {
			throw new IllegalStateException("Active user account not found.");
		}
		return user;
	}

	private void populateAccountMetadata(UserProfileFormModel form, UsersMstEntity user) {
		form.setUserId(user.getUserId());
		form.setUserName(user.getUserName());
		form.setRoleName(user.getRole() != null ? user.getRole().getRoleName() : "N/A");
		form.setIsActive(user.getIsActive());
		form.setLastLoginTime(user.getLastLoginTime());
		form.setLastPwdModifyDate(user.getLastPwdModifyDate());
	}

	private void validateProfilePhoto(MultipartFile file) {
		if (file.getSize() > MAX_PHOTO_SIZE_BYTES) {
			throw new FileHandlingException("Profile photo must not exceed 2 MB.");
		}
		String originalName = file.getOriginalFilename();
		if (originalName == null || !originalName.contains(".")) {
			throw new FileHandlingException("Profile photo must be a JPG, JPEG, or PNG image.");
		}
		String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
		if (!ALLOWED_PHOTO_EXTENSIONS.contains(extension)) {
			throw new FileHandlingException(
					"Invalid profile photo format '." + extension + "'. Allowed formats: jpg, jpeg, png.");
		}
		String contentType = file.getContentType();
		if (contentType != null && !contentType.isBlank()
				&& !ALLOWED_PHOTO_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
			throw new FileHandlingException("Profile photo must be a JPG, JPEG, or PNG image.");
		}
	}

	private String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

}
