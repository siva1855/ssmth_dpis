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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.common.entity.CertificateTypeMstEntity;
import com.ssmth.dpis.educationjob.dto.SSCAcademicDetailsDTO;
import com.ssmth.dpis.educationjob.dto.SSCCertificateDTO;
import com.ssmth.dpis.educationjob.dto.SSCClassmateDTO;
import com.ssmth.dpis.educationjob.dto.SSCPhotoDTO;
import com.ssmth.dpis.educationjob.dto.SSCStepsDTO;
import com.ssmth.dpis.educationjob.entity.SSCCertificateEntity;
import com.ssmth.dpis.educationjob.entity.SSCPhotoEntity;
import com.ssmth.dpis.educationjob.service.SSCEntryService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/ssc")
public class SSCController {

	private static final Logger logger = LoggerFactory.getLogger(SSCController.class);

	@Autowired
	private SSCEntryService sscEntryService;

	/* ===== Step definitions ===== */
	public static final List<SSCStepsDTO> SSC_STEPS = Arrays.asList(
			new SSCStepsDTO("academicInfo",      "/ssc/academicDetails",    "Academic Details"),
			new SSCStepsDTO("certificatesInfo",  "/ssc/certificatesUpload", "Certificates Upload"),
			new SSCStepsDTO("classmatesInfo",    "/ssc/classmates",         "Classmate Details"),
			new SSCStepsDTO("uploadPhotosInfo",  "/ssc/uploadPhotos",       "Upload Photos"));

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

	/* ================================================================
	   TAB 1 – Academic Details
	   ================================================================ */

	@GetMapping("/academicDetails")
	public String academicDetails(Model model, HttpServletRequest request) {
		setStepAttributes(model, "academicInfo");

		List<CertificateTypeMstEntity> sscCertList = sscEntryService.getSSCCertificatesList("SSC");
		model.addAttribute("sscCertificates", sscCertList);

		String userId = getLoggedInUserId(request);
		List<SSCAcademicDetailsDTO> academicList = sscEntryService.getAcademicDetailsList(userId);
		model.addAttribute("academicList", academicList);

		return "education_ssc/sscForm";
	}

	/** Save (Add / Update) Academic Details */
	@PostMapping("/saveAcademic")
	public String saveAcademic(@ModelAttribute SSCAcademicDetailsDTO academicDTO, HttpServletRequest request) {
		logger.info("saveAcademic called with: {}", academicDTO);
		String userId = getLoggedInUserId(request);
		sscEntryService.saveAcademicDetails(academicDTO, userId);
		return "redirect:/ssc/academicDetails";
	}

	/** Get single Academic record as JSON (for edit form population) */
	@GetMapping("/academicDetails/get/{id}")
	@ResponseBody
	public ResponseEntity<?> getAcademic(@PathVariable Long id) {
		SSCAcademicDetailsDTO dto = sscEntryService.getAcademicDetailsById(id);
		if (dto != null) {
			return ResponseEntity.ok(dto);
		}
		return ResponseEntity.ok(Collections.emptyMap());
	}

	/** Delete Academic record */
	@GetMapping("/academicDetails/delete/{id}")
	public String deleteAcademic(@PathVariable Long id) {
		sscEntryService.deleteAcademicDetails(id);
		return "redirect:/ssc/academicDetails";
	}

	/* ================================================================
	   TAB 2 – Certificates Upload
	   ================================================================ */

	@GetMapping("/certificatesUpload")
	public String certificatesUpload(Model model, HttpServletRequest request) {
		setStepAttributes(model, "certificatesInfo");

		List<CertificateTypeMstEntity> sscCertList = sscEntryService.getSSCCertificatesList("SSC");
		model.addAttribute("sscCertificates", sscCertList);

		String userId = getLoggedInUserId(request);
		List<SSCCertificateDTO> certificateList = sscEntryService.getCertificateList(userId);
		model.addAttribute("certificateList", certificateList);

		return "education_ssc/sscForm";
	}

	/** Save (Add / Update) Certificate */
	@PostMapping("/saveCertificate")
	public String saveCertificate(
			@ModelAttribute SSCCertificateDTO certDTO,
			@RequestParam(value = "certificateFile", required = false) MultipartFile certificateFile,
			HttpServletRequest request) {
		logger.info("saveCertificate called with: {}", certDTO);
		String userId = getLoggedInUserId(request);
		sscEntryService.saveCertificate(certDTO, certificateFile, userId);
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

	/** Delete Certificate record */
	@GetMapping("/certificate/delete/{id}")
	public String deleteCertificate(@PathVariable Long id) {
		sscEntryService.deleteCertificate(id);
		return "redirect:/ssc/certificatesUpload";
	}

	/** View / Download single Certificate file */
	@GetMapping("/certificate/view/{id}")
	@ResponseBody
	public ResponseEntity<byte[]> viewCertificate(@PathVariable Long id) {
		SSCCertificateEntity cert = sscEntryService.getCertificateEntity(id);
		if (cert != null && cert.getFileData() != null) {
			MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
			if (cert.getFileType() != null) {
				try {
					mediaType = MediaType.parseMediaType(cert.getFileType());
				} catch (Exception ignored) {
				}
			}
			return ResponseEntity.ok()
					.contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + cert.getFileName() + "\"")
					.body(cert.getFileData());
		}
		return ResponseEntity.notFound().build();
	}

	/* ================================================================
	   TAB 3 – Classmate Details
	   ================================================================ */

	@GetMapping("/classmates")
	public String classmates(Model model, HttpServletRequest request) {
		setStepAttributes(model, "classmatesInfo");

		String userId = getLoggedInUserId(request);
		List<SSCClassmateDTO> classmateList = sscEntryService.getClassmateList(userId);
		model.addAttribute("classmateList", classmateList);

		return "education_ssc/sscForm";
	}

	/** Save (Add / Update) Classmate */
	@PostMapping("/saveClassmate")
	public String saveClassmate(@ModelAttribute SSCClassmateDTO classmateDTO, HttpServletRequest request) {
		logger.info("saveClassmate called with: {}", classmateDTO);
		String userId = getLoggedInUserId(request);
		sscEntryService.saveClassmate(classmateDTO, userId);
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

	/** Delete Classmate record */
	@GetMapping("/classmate/delete/{id}")
	public String deleteClassmate(@PathVariable Long id) {
		sscEntryService.deleteClassmate(id);
		return "redirect:/ssc/classmates";
	}

	/* ================================================================
	   TAB 4 – Upload Photos
	   ================================================================ */

	@GetMapping("/uploadPhotos")
	public String uploadPhotos(Model model, HttpServletRequest request) {
		setStepAttributes(model, "uploadPhotosInfo");

		String userId = getLoggedInUserId(request);
		List<SSCPhotoDTO> photoList = sscEntryService.getPhotoList(userId);
		model.addAttribute("photoList", photoList);

		return "education_ssc/sscForm";
	}

	/** Save (Add / Update) Photo */
	@PostMapping("/savePhoto")
	public String savePhoto(
			@ModelAttribute SSCPhotoDTO photoDTO,
			@RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
			HttpServletRequest request) {
		logger.info("savePhoto called with: {}", photoDTO);
		String userId = getLoggedInUserId(request);
		sscEntryService.savePhoto(photoDTO, photoFile, userId);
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

	/** Delete Photo record */
	@GetMapping("/photo/delete/{id}")
	public String deletePhoto(@PathVariable Long id) {
		sscEntryService.deletePhoto(id);
		return "redirect:/ssc/uploadPhotos";
	}

	/** View / Stream Photo */
	@GetMapping("/photo/view/{id}")
	@ResponseBody
	public ResponseEntity<byte[]> viewPhoto(@PathVariable Long id) {
		SSCPhotoEntity photo = sscEntryService.getPhotoEntity(id);
		if (photo != null && photo.getFileData() != null) {
			MediaType mediaType = MediaType.IMAGE_JPEG;
			if (photo.getFileType() != null) {
				try {
					mediaType = MediaType.parseMediaType(photo.getFileType());
				} catch (Exception ignored) {
				}
			}
			return ResponseEntity.ok()
					.contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + photo.getFileName() + "\"")
					.body(photo.getFileData());
		}
		return ResponseEntity.notFound().build();
	}

}
