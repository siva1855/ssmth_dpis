package com.ssmth.dpis.educationjob.controller;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ssmth.dpis.common.exception.FileHandlingException;
import com.ssmth.dpis.educationjob.dto.SSCAcademicDetailsDTO;
import com.ssmth.dpis.educationjob.dto.SSCCertificateDTO;
import com.ssmth.dpis.educationjob.dto.SSCClassmateDTO;
import com.ssmth.dpis.educationjob.dto.SSCPhotoDTO;
import com.ssmth.dpis.educationjob.dto.SSCStepsDTO;
import com.ssmth.dpis.educationjob.entity.CertificateTypeMstEntity;
import com.ssmth.dpis.educationjob.entity.SSCCertificateEntity;
import com.ssmth.dpis.educationjob.entity.SSCPhotoEntity;
import com.ssmth.dpis.educationjob.service.SSCEntryService;
import com.ssmth.dpis.educationjob.validation.SSCAcademicDetailsValidator;
import com.ssmth.dpis.educationjob.validation.SSCCertificateValidator;
import com.ssmth.dpis.educationjob.validation.SSCClassmateValidator;
import com.ssmth.dpis.educationjob.validation.SSCPhotoValidator;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/ssc")
public class SSCController {

	private static final Logger logger = LoggerFactory.getLogger(SSCController.class);

	@Autowired
	private SSCEntryService sscEntryService;

	@Autowired
	private SSCAcademicDetailsValidator academicValidator;

	@Autowired
	private SSCCertificateValidator certificateValidator;

	@Autowired
	private SSCClassmateValidator classmateValidator;

	@Autowired
	private SSCPhotoValidator photoValidator;

	/* ===== Step definitions ===== */
	public static final List<SSCStepsDTO> SSC_STEPS = Arrays.asList(
			new SSCStepsDTO("academicInfo", "/ssc/academicDetails", "Academic Details"),
			new SSCStepsDTO("certificatesInfo", "/ssc/certificatesUpload", "Certificates Upload"),
			new SSCStepsDTO("classmatesInfo", "/ssc/classmates", "Classmate Details"),
			new SSCStepsDTO("uploadPhotosInfo", "/ssc/uploadPhotos", "Upload Photos"));

	@ModelAttribute("steps")
	public List<SSCStepsDTO> steps() {
		return SSC_STEPS;
	}

	private void setStepAttributes(Model model, String stepKey) {
		model.addAttribute("currentStep", stepKey);
		int currentIndex = 0;
		for (int i = 0; i < SSC_STEPS.size(); i++) {
			if (SSC_STEPS.get(i).getKey().equals(stepKey)) {
				currentIndex = i;
				break;
			}
		}
		model.addAttribute("currentIndex", currentIndex);
	}

	private String getLoggedInUserId(HttpServletRequest request) {
		if (request != null) {
			HttpSession session = request.getSession(false);
			if (session != null) {
				String userId = (String) session.getAttribute("userId");
				if (userId != null && !userId.isBlank()) {
					return userId;
				}
			}
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
			return auth.getName();
		}
		return null;
	}

	/*
	 * ================================================================ TAB 1 –
	 * Academic Details
	 * ================================================================
	 */

	@GetMapping("/academicDetails")
	public String academicDetails(Model model, HttpServletRequest request) {
		setStepAttributes(model, "academicInfo");

		List<CertificateTypeMstEntity> sscCertList = sscEntryService.getSSCCertificatesList("SSC");
		model.addAttribute("sscCertificates", sscCertList);

		String userId = getLoggedInUserId(request);
		SSCAcademicDetailsDTO academicDetails = sscEntryService.getAcademicDetailsForUser(userId);
		model.addAttribute("academicDetails", academicDetails != null ? academicDetails : new SSCAcademicDetailsDTO());

		return "education_ssc/sscAcademicDetails";
	}

	/** Save (Add / Update) Academic Details – single record per user */
	@PostMapping("/saveAcademic")
	public String saveAcademic(@ModelAttribute SSCAcademicDetailsDTO academicDTO, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {
		logger.info("saveAcademic called with: {}", academicDTO);
		try {
			List<String> validationErrors = academicValidator.validate(academicDTO);
			if (!validationErrors.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage", String.join(" ", validationErrors));
				return "redirect:/ssc/academicDetails";
			}

			String userId = getLoggedInUserId(request);
			boolean isUpdate = (academicDTO.getId() != null)
					|| (sscEntryService.getAcademicDetailsForUser(userId) != null);
			sscEntryService.saveAcademicDetails(academicDTO, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					isUpdate ? "Academic details updated successfully." : "Academic details saved successfully.");
		} catch (Exception e) {
			logger.error("Error saving academic details: {}", e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to save academic details. Please try again.");
		}
		return "redirect:/ssc/academicDetails";
	}

	/** Get single Academic record as JSON */
	@GetMapping("/academicDetails/get/{id}")
	@ResponseBody
	public ResponseEntity<?> getAcademic(@PathVariable Long id) {
		SSCAcademicDetailsDTO dto = sscEntryService.getAcademicDetailsById(id);
		if (dto != null) {
			return ResponseEntity.ok(dto);
		}
		return ResponseEntity.ok(Collections.emptyMap());
	}

	/*
	 * ================================================================ TAB 2 –
	 * Certificates Upload
	 * ================================================================
	 */

	@GetMapping("/certificatesUpload")
	public String certificatesUpload(Model model, HttpServletRequest request) {
		setStepAttributes(model, "certificatesInfo");

		List<CertificateTypeMstEntity> sscCertList = sscEntryService.getSSCCertificatesList("SSC");
		model.addAttribute("sscCertificates", sscCertList);

		String userId = getLoggedInUserId(request);
		List<SSCCertificateDTO> certificateList = sscEntryService.getCertificateList(userId);
		model.addAttribute("certificateList", certificateList);

		return "education_ssc/sscCertificatesUpload";
	}

	/** Save (Add / Update) Certificate */
	@PostMapping("/saveCertificate")
	public String saveCertificate(@ModelAttribute SSCCertificateDTO certDTO,
			@RequestParam(value = "certificateFile", required = false) MultipartFile certificateFile,
			HttpServletRequest request, RedirectAttributes redirectAttributes) {
		logger.info("saveCertificate called with: {}", certDTO);
		try {
			String userId = getLoggedInUserId(request);
			List<String> validationErrors = certificateValidator.validate(certDTO, certificateFile, userId);
			if (!validationErrors.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage", String.join(" ", validationErrors));
				return "redirect:/ssc/certificatesUpload";
			}

			boolean isUpdate = (certDTO.getId() != null || certDTO.getCertId() != null);
			sscEntryService.saveCertificate(certDTO, certificateFile, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					isUpdate ? "Certificate updated successfully." : "Certificate uploaded successfully.");
		} catch (FileHandlingException e) {
			logger.warn("Certificate validation/upload error: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
		} catch (Exception e) {
			logger.error("Error saving certificate: {}", e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to save certificate. Please try again.");
		}
		return "redirect:/ssc/certificatesUpload";
	}

	/** Get single Certificate record as JSON */
	@GetMapping("/certificate/get/{id}")
	@ResponseBody
	public ResponseEntity<?> getCertificate(@PathVariable Long id) {
		SSCCertificateDTO dto = sscEntryService.getCertificateById(id);
		if (dto != null) {
			return ResponseEntity.ok(dto);
		}
		return ResponseEntity.ok(Collections.emptyMap());
	}

	/** Delete Certificate record (soft delete + audit log) */
	@GetMapping("/certificate/delete/{id}")
	public String deleteCertificate(@PathVariable Long id, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {
		try {
			String userId = getLoggedInUserId(request);
			sscEntryService.deleteCertificate(id, userId);
			redirectAttributes.addFlashAttribute("successMessage", "Certificate deleted successfully.");
		} catch (Exception e) {
			logger.error("Error deleting certificate id {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to delete certificate. Please try again.");
		}
		return "redirect:/ssc/certificatesUpload";
	}

	/** View / Download single Certificate file */
	@GetMapping("/certificate/view/{id}")
	@ResponseBody
	public ResponseEntity<byte[]> viewCertificate(@PathVariable Long id) {
		SSCCertificateEntity cert = sscEntryService.getCertificateEntity(id);
		byte[] fileData = sscEntryService.getCertificateFileBytes(cert);
		if (cert != null && fileData != null) {
			MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
			if (cert.getFileType() != null) {
				try {
					mediaType = MediaType.parseMediaType(cert.getFileType());
				} catch (Exception ignored) {
				}
			}
			String fileName = sscEntryService.extractFileName(cert.getFilePath());
			return ResponseEntity.ok().contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + (fileName != null ? fileName : "certificate") + "\"")
					.body(fileData);
		}
		return ResponseEntity.notFound().build();
	}

	/*
	 * ================================================================ TAB 3 –
	 * Classmate Details
	 * ================================================================
	 */

	@GetMapping("/classmates")
	public String classmates(Model model, HttpServletRequest request) {
		setStepAttributes(model, "classmatesInfo");

		String userId = getLoggedInUserId(request);
		List<SSCClassmateDTO> classmateList = sscEntryService.getClassmateList(userId);
		model.addAttribute("classmateList", classmateList);

		return "education_ssc/sscClassmates";
	}

	/** Save (Add / Update) Classmate */
	@PostMapping("/saveClassmate")
	public String saveClassmate(@ModelAttribute SSCClassmateDTO classmateDTO, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {
		logger.info("saveClassmate called with: {}", classmateDTO);
		try {
			String userId = getLoggedInUserId(request);
			List<String> validationErrors = classmateValidator.validate(classmateDTO, userId);
			if (!validationErrors.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage", String.join(" ", validationErrors));
				return "redirect:/ssc/classmates";
			}

			boolean isUpdate = (classmateDTO.getId() != null || classmateDTO.getCmId() != null);
			sscEntryService.saveClassmate(classmateDTO, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					isUpdate ? "Classmate details updated successfully." : "Classmate details saved successfully.");
		} catch (Exception e) {
			logger.error("Error saving classmate details: {}", e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to save classmate details. Please try again.");
		}
		return "redirect:/ssc/classmates";
	}

	/** Get single Classmate record as JSON */
	@GetMapping("/classmate/get/{id}")
	@ResponseBody
	public ResponseEntity<?> getClassmate(@PathVariable Long id) {
		SSCClassmateDTO dto = sscEntryService.getClassmateById(id);
		if (dto != null) {
			return ResponseEntity.ok(dto);
		}
		return ResponseEntity.ok(Collections.emptyMap());
	}

	/** Delete Classmate record (soft delete + audit log) */
	@GetMapping("/classmate/delete/{id}")
	public String deleteClassmate(@PathVariable Long id, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {
		try {
			String userId = getLoggedInUserId(request);
			sscEntryService.deleteClassmate(id, userId);
			redirectAttributes.addFlashAttribute("successMessage", "Classmate details deleted successfully.");
		} catch (Exception e) {
			logger.error("Error deleting classmate id {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to delete classmate details. Please try again.");
		}
		return "redirect:/ssc/classmates";
	}

	/*
	 * ================================================================ TAB 4 –
	 * Upload Photos
	 * ================================================================
	 */

	@GetMapping("/uploadPhotos")
	public String uploadPhotos(Model model, HttpServletRequest request) {
		setStepAttributes(model, "uploadPhotosInfo");

		String userId = getLoggedInUserId(request);
		List<SSCPhotoDTO> photoList = sscEntryService.getPhotoList(userId);
		model.addAttribute("photoList", photoList);

		return "education_ssc/sscUploadPhotos";
	}

	/** Save (Add / Update) Photo */
	@PostMapping("/savePhoto")
	public String savePhoto(@ModelAttribute SSCPhotoDTO photoDTO,
			@RequestParam(value = "photoFile", required = false) MultipartFile photoFile, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {
		logger.info("savePhoto called with: {}", photoDTO);
		try {
			String userId = getLoggedInUserId(request);
			List<String> validationErrors = photoValidator.validate(photoDTO, photoFile, userId);
			if (!validationErrors.isEmpty()) {
				redirectAttributes.addFlashAttribute("errorMessage", String.join(" ", validationErrors));
				return "redirect:/ssc/uploadPhotos";
			}

			boolean isUpdate = (photoDTO.getId() != null || photoDTO.getPhotoId() != null);
			sscEntryService.savePhoto(photoDTO, photoFile, userId);
			redirectAttributes.addFlashAttribute("successMessage",
					isUpdate ? "Photo updated successfully." : "Photo uploaded successfully.");
		} catch (FileHandlingException e) {
			logger.warn("Photo validation/upload error: {}", e.getMessage());
			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
		} catch (Exception e) {
			logger.error("Error saving photo: {}", e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to save photo. Please try again.");
		}
		return "redirect:/ssc/uploadPhotos";
	}

	/** Get single Photo record as JSON */
	@GetMapping("/photo/get/{id}")
	@ResponseBody
	public ResponseEntity<?> getPhoto(@PathVariable Long id) {
		SSCPhotoDTO dto = sscEntryService.getPhotoById(id);
		if (dto != null) {
			return ResponseEntity.ok(dto);
		}
		return ResponseEntity.ok(Collections.emptyMap());
	}

	/** Delete Photo record (soft delete + audit log) */
	@GetMapping("/photo/delete/{id}")
	public String deletePhoto(@PathVariable Long id, HttpServletRequest request,
			RedirectAttributes redirectAttributes) {
		try {
			String userId = getLoggedInUserId(request);
			sscEntryService.deletePhoto(id, userId);
			redirectAttributes.addFlashAttribute("successMessage", "Photo deleted successfully.");
		} catch (Exception e) {
			logger.error("Error deleting photo id {}: {}", id, e.getMessage(), e);
			redirectAttributes.addFlashAttribute("errorMessage",
					"Unable to delete photo. Please try again.");
		}
		return "redirect:/ssc/uploadPhotos";
	}

	/** View / Stream Photo */
	@GetMapping("/photo/view/{id}")
	@ResponseBody
	public ResponseEntity<byte[]> viewPhoto(@PathVariable Long id) {
		SSCPhotoEntity photo = sscEntryService.getPhotoEntity(id);
		byte[] fileData = sscEntryService.getPhotoFileBytes(photo);
		if (photo != null && fileData != null) {
			MediaType mediaType = MediaType.IMAGE_JPEG;
			if (photo.getFileType() != null) {
				try {
					mediaType = MediaType.parseMediaType(photo.getFileType());
				} catch (Exception ignored) {
				}
			}
			String fileName = sscEntryService.extractFileName(photo.getFilePath());
			return ResponseEntity.ok().contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION,
							"inline; filename=\"" + (fileName != null ? fileName : "photo") + "\"")
					.body(fileData);
		}
		return ResponseEntity.notFound().build();
	}

}
