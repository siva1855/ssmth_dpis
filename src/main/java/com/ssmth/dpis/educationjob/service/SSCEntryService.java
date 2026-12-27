package com.ssmth.dpis.educationjob.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;

import com.ssmth.dpis.common.filehandling.FileDeleteController;
import com.ssmth.dpis.common.filehandling.FilePreviewController;
import com.ssmth.dpis.common.filehandling.FileUploadController;
import com.ssmth.dpis.common.entity.CertificateTypeMstEntity;
import com.ssmth.dpis.common.exception.FileHandlingException;
import com.ssmth.dpis.common.repository.CertificateTypeMstRepository;
import com.ssmth.dpis.common.util.CommonUtils;
import com.ssmth.dpis.educationjob.dto.SSCAcademicDetailsDTO;
import com.ssmth.dpis.educationjob.dto.SSCCertificateDTO;
import com.ssmth.dpis.educationjob.dto.SSCClassmateDTO;
import com.ssmth.dpis.educationjob.dto.SSCPhotoDTO;
import com.ssmth.dpis.educationjob.entity.SSCAcademicDetailsEntity;
import com.ssmth.dpis.educationjob.entity.SSCCertificateEntity;
import com.ssmth.dpis.educationjob.entity.SSCClassmateEntity;
import com.ssmth.dpis.educationjob.entity.SSCPhotoEntity;
import com.ssmth.dpis.educationjob.repository.SSCAcademicDetailsRepository;
import com.ssmth.dpis.educationjob.repository.SSCCertificateRepository;
import com.ssmth.dpis.educationjob.repository.SSCClassmateRepository;
import com.ssmth.dpis.educationjob.repository.SSCPhotoRepository;

@Service
@Transactional
public class SSCEntryService {

	private static final Logger logger = LoggerFactory.getLogger(SSCEntryService.class);
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

	@Autowired
	private CertificateTypeMstRepository certTypeMstRepo;

	@Autowired
	private SSCAcademicDetailsRepository academicRepo;

	@Autowired
	private SSCCertificateRepository certRepo;

	@Autowired
	private SSCClassmateRepository classmateRepo;

	@Autowired
	private SSCPhotoRepository photoRepo;

	@Autowired
	private FileUploadController fileUploadController;

	@Autowired
	private FilePreviewController filePreviewController;

	@Autowired
	private FileDeleteController fileDeleteController;

	public List<CertificateTypeMstEntity> getSSCCertificatesList(String certType) {
		return certTypeMstRepo.findAllByActiveFlgTrueAndCertificateType(certType);
	}

	/* ================================================================
	   TAB 1 – Academic Details Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public List<SSCAcademicDetailsDTO> getAcademicDetailsList(String userId) {
		List<SSCAcademicDetailsEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = academicRepo.findByUserIdOrderByIdDesc(userId);
			if (list == null || list.isEmpty()) {
				list = academicRepo.findAllByOrderByIdDesc();
			}
		} else {
			list = academicRepo.findAllByOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToAcademicDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCAcademicDetailsDTO getAcademicDetailsById(Long id) {
		return academicRepo.findById(id).map(this::mapToAcademicDTO).orElse(null);
	}

	public SSCAcademicDetailsDTO saveAcademicDetails(SSCAcademicDetailsDTO dto, String userId) {
		logger.info("Saving academic details: {}", dto);
		SSCAcademicDetailsEntity entity;
		if (dto.getId() != null) {
			entity = academicRepo.findById(dto.getId()).orElse(new SSCAcademicDetailsEntity());
		} else {
			entity = new SSCAcademicDetailsEntity();
		}

		entity.setCandidateName(dto.getCandidateName());
		entity.setDateOfBirth(dto.getDateOfBirth());
		entity.setHallTicketNo(dto.getHallTicketNo());
		entity.setBatchYear(dto.getBatchYear());
		entity.setPassType(dto.getPassType());
		entity.setDivision(dto.getDivision());
		entity.setSchoolName(dto.getSchoolName());
		entity.setSchoolAddress(dto.getSchoolAddress());
		entity.setTotalMarks(dto.getTotalMarks());
		entity.setObtainedMarks(dto.getObtainedMarks());

		// Calculate or set percentage
		if (dto.getTotalMarks() != null && dto.getTotalMarks() > 0 && dto.getObtainedMarks() != null) {
			double pct = (dto.getObtainedMarks() * 100.0) / dto.getTotalMarks();
			BigDecimal bd = BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP);
			entity.setPercentage(bd.doubleValue());
		} else if (dto.getPercentage() != null) {
			entity.setPercentage(dto.getPercentage());
		}

		if (userId != null && !userId.isBlank()) {
			entity.setUserId(userId);
		}

		SSCAcademicDetailsEntity saved = academicRepo.save(entity);
		return mapToAcademicDTO(saved);
	}

	public void deleteAcademicDetails(Long id) {
		logger.info("Deleting academic details id: {}", id);
		academicRepo.deleteById(id);
	}

	private SSCAcademicDetailsDTO mapToAcademicDTO(SSCAcademicDetailsEntity entity) {
		return new SSCAcademicDetailsDTO(
				entity.getId(),
				entity.getCandidateName(),
				entity.getDateOfBirth(),
				entity.getHallTicketNo(),
				entity.getBatchYear(),
				entity.getPassType(),
				entity.getDivision(),
				entity.getSchoolName(),
				entity.getSchoolAddress(),
				entity.getTotalMarks(),
				entity.getObtainedMarks(),
				entity.getPercentage());
	}

	/* ================================================================
	   TAB 2 – Certificate Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public List<SSCCertificateDTO> getCertificateList(String userId) {
		List<SSCCertificateEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = certRepo.findByUserIdOrderByIdDesc(userId);
			if (list == null || list.isEmpty()) {
				list = certRepo.findAllByOrderByIdDesc();
			}
		} else {
			list = certRepo.findAllByOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToCertificateDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCCertificateDTO getCertificateById(Long id) {
		return certRepo.findById(id).map(this::mapToCertificateDTO).orElse(null);
	}

	@Transactional(readOnly = true)
	public SSCCertificateEntity getCertificateEntity(Long id) {
		return certRepo.findById(id).orElse(null);
	}

	public byte[] getCertificateFileBytes(SSCCertificateEntity entity) {
		if (entity == null || entity.getFilePath() == null || entity.getFilePath().isBlank()) {
			return null;
		}
		try {
			return filePreviewController.getFileBytes(entity.getFilePath());
		} catch (FileHandlingException e) {
			logger.warn("Unable to load file bytes for certificate id {}: {}", entity.getId(), e.getMessage());
			return null;
		}
	}

	public String extractFileName(String filePath) {
		if (filePath == null || filePath.isBlank()) {
			return null;
		}
		String normalized = filePath.replace("\\", "/");
		int lastSlash = normalized.lastIndexOf('/');
		return lastSlash >= 0 ? normalized.substring(lastSlash + 1) : normalized;
	}

	public SSCCertificateDTO saveCertificate(SSCCertificateDTO dto, MultipartFile file, String userId) {
		logger.info("Saving certificate: {}", dto);
		Long id = dto.getId() != null ? dto.getId() : dto.getCertId();
		boolean isNew = (id == null);
		SSCCertificateEntity entity;
		if (id != null) {
			entity = certRepo.findById(id).orElse(new SSCCertificateEntity());
			if (entity.getId() == null) {
				isNew = true;
			}
		} else {
			entity = new SSCCertificateEntity();
		}

		SSCAcademicDetailsEntity academic = getLatestAcademicDetails(userId);
		if (academic.getHallTicketNo() == null || academic.getHallTicketNo().isBlank()) {
			throw new FileHandlingException(
					"Hall Ticket Number is required in 10th Academic Details before saving certificates.");
		}
		entity.setHallticketNo(academic.getHallTicketNo());

		if (dto.getCertificateTypeId() != null) {
			entity.setCertificateTypeId(dto.getCertificateTypeId());
			Optional<CertificateTypeMstEntity> certTypeOpt = certTypeMstRepo.findById(dto.getCertificateTypeId());
			if (certTypeOpt.isPresent()) {
				entity.setCertificateTypeName(certTypeOpt.get().getCertificateName());
			}
		}

		LocalDateTime now = LocalDateTime.now();
		if (file != null && !file.isEmpty()) {
			try {
				// Store physical file into D:/upload_ssmth_dpis_docs/educationDocs/10th/<hallTicketNo>_<candidateName>
				String uploadSubDir = buildSSCUploadSubDir(academic, "certificates");
				String filePrefix = (entity.getCertificateTypeName() != null && !entity.getCertificateTypeName().isBlank())
						? entity.getCertificateTypeName()
						: "certificate";
				String relativePath = fileUploadController.uploadFile(file, uploadSubDir, filePrefix);
				long fileSizeKb = Math.max(1L, (long) Math.ceil(file.getSize() / 1024.0));
				entity.setFileType(file.getContentType());
				entity.setFileSize(fileSizeKb);
				entity.setFilePath(relativePath);
			} catch (FileHandlingException e) {
				logger.warn("Certificate upload validation/handling failed: {}", e.getMessage());
				throw e;
			}
		}

		entity.setActiveFlg(true);
		if (isNew || entity.getCreatedDate() == null) {
			entity.setCreatedDate(now);
		}
		entity.setUpdatedDate(now);

		if (userId != null && !userId.isBlank()) {
			entity.setUserId(userId);
		}
		entity.setUserIPAddress(CommonUtils.getClientIpAddress());

		SSCCertificateEntity saved = certRepo.save(entity);
		return mapToCertificateDTO(saved);
	}

	public void deleteCertificate(Long id) {
		logger.info("Deleting certificate id: {}", id);
		certRepo.findById(id).ifPresent(entity -> {
			if (entity.getFilePath() != null) {
				fileDeleteController.deletePhysicalFile(entity.getFilePath());
			}
		});
		certRepo.deleteById(id);
	}

	private SSCCertificateDTO mapToCertificateDTO(SSCCertificateEntity entity) {
		String filePath = entity.getFilePath() != null
				? filePreviewController.toPreviewUrl(entity.getFilePath())
				: ("/ssc/certificate/view/" + entity.getId());
		LocalDateTime timestamp = entity.getUpdatedDate() != null ? entity.getUpdatedDate() : entity.getCreatedDate();
		String uploadDate = timestamp != null ? timestamp.format(DATE_FORMATTER) : null;
		return new SSCCertificateDTO(
				entity.getId(),
				entity.getCertificateTypeId(),
				entity.getCertificateTypeName(),
				extractFileName(entity.getFilePath()),
				filePath,
				entity.getFileType(),
				uploadDate);
	}

	/* ================================================================
	   TAB 3 – Classmate Details Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public List<SSCClassmateDTO> getClassmateList(String userId) {
		List<SSCClassmateEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = classmateRepo.findByUserIdOrderByIdDesc(userId);
			if (list == null || list.isEmpty()) {
				list = classmateRepo.findAllByOrderByIdDesc();
			}
		} else {
			list = classmateRepo.findAllByOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToClassmateDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCClassmateDTO getClassmateById(Long id) {
		return classmateRepo.findById(id).map(this::mapToClassmateDTO).orElse(null);
	}

	public SSCClassmateDTO saveClassmate(SSCClassmateDTO dto, String userId) {
		logger.info("Saving classmate: {}", dto);
		Long id = dto.getId() != null ? dto.getId() : dto.getCmId();
		SSCClassmateEntity entity;
		if (id != null) {
			entity = classmateRepo.findById(id).orElse(new SSCClassmateEntity());
		} else {
			entity = new SSCClassmateEntity();
		}

		entity.setName(dto.getName());
		entity.setMobile(dto.getMobile());
		entity.setGender(dto.getGender());

		if (userId != null && !userId.isBlank()) {
			entity.setUserId(userId);
		}

		SSCClassmateEntity saved = classmateRepo.save(entity);
		return mapToClassmateDTO(saved);
	}

	public void deleteClassmate(Long id) {
		logger.info("Deleting classmate id: {}", id);
		classmateRepo.deleteById(id);
	}

	private SSCClassmateDTO mapToClassmateDTO(SSCClassmateEntity entity) {
		return new SSCClassmateDTO(
				entity.getId(),
				entity.getName(),
				entity.getMobile(),
				entity.getGender());
	}

	/* ================================================================
	   TAB 4 – Photo Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public List<SSCPhotoDTO> getPhotoList(String userId) {
		List<SSCPhotoEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = photoRepo.findByUserIdOrderByIdDesc(userId);
			if (list == null || list.isEmpty()) {
				list = photoRepo.findAllByOrderByIdDesc();
			}
		} else {
			list = photoRepo.findAllByOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToPhotoDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCPhotoDTO getPhotoById(Long id) {
		return photoRepo.findById(id).map(this::mapToPhotoDTO).orElse(null);
	}

	@Transactional(readOnly = true)
	public SSCPhotoEntity getPhotoEntity(Long id) {
		SSCPhotoEntity entity = photoRepo.findById(id).orElse(null);
		if (entity != null && (entity.getFileData() == null || entity.getFileData().length == 0)) {
			if (entity.getFilePath() != null) {
				try {
					byte[] bytes = filePreviewController.getFileBytes(entity.getFilePath());
					entity.setFileData(bytes);
				} catch (FileHandlingException e) {
					logger.warn("Unable to load file bytes for record id {}: {}", id, e.getMessage());
				}
			}
		}
		return entity;
	}

	public SSCPhotoDTO savePhoto(SSCPhotoDTO dto, MultipartFile file, String userId) {
		logger.info("Saving photo: {}", dto);
		Long id = dto.getId() != null ? dto.getId() : dto.getPhotoId();
		SSCPhotoEntity entity;
		if (id != null) {
			entity = photoRepo.findById(id).orElse(new SSCPhotoEntity());
		} else {
			entity = new SSCPhotoEntity();
		}

		entity.setTitle(dto.getTitle());

		if (file != null && !file.isEmpty()) {
			try {
				// Store physical file into D:/upload_ssmth_dpis_docs/educationDocs/10th/<candidateName>_<hallTicketNo>
				String uploadSubDir = buildSSCUploadSubDir(getLatestAcademicDetails(userId), "classmatePhotos");
				String filePrefix = (dto.getTitle() != null && !dto.getTitle().isBlank())
						? dto.getTitle()
						: "photo";
				String relativePath = fileUploadController.uploadFile(file, uploadSubDir, filePrefix);
				entity.setFileName(file.getOriginalFilename());
				entity.setFileType(file.getContentType());
				entity.setFileSize(file.getSize());
				entity.setFileData(file.getBytes());
				entity.setFilePath(relativePath);
				entity.setUploadDate(LocalDateTime.now().format(DATE_FORMATTER));
			} catch (FileHandlingException e) {
				logger.warn("Photo upload validation/handling failed: {}", e.getMessage());
				throw e;
			} catch (IOException e) {
				logger.error("Error reading photo file '{}': {}", file.getOriginalFilename(), e.getMessage(), e);
				throw new FileHandlingException("Error reading photo file '" + file.getOriginalFilename() + "'.", e);
			}
		}

		if (userId != null && !userId.isBlank()) {
			entity.setUserId(userId);
		}

		SSCPhotoEntity saved = photoRepo.save(entity);
		return mapToPhotoDTO(saved);
	}

	public void deletePhoto(Long id) {
		logger.info("Deleting photo id: {}", id);
		photoRepo.findById(id).ifPresent(entity -> {
			if (entity.getFilePath() != null) {
				fileDeleteController.deletePhysicalFile(entity.getFilePath());
			}
		});
		photoRepo.deleteById(id);
	}

	private SSCAcademicDetailsEntity getLatestAcademicDetails(String userId) {
		List<SSCAcademicDetailsEntity> list = null;
		if (userId != null && !userId.isBlank()) {
			list = academicRepo.findByUserIdOrderByIdDesc(userId);
		}
		if (list == null || list.isEmpty()) {
			list = academicRepo.findAllByOrderByIdDesc();
		}
		if (list == null || list.isEmpty()) {
			throw new FileHandlingException(
					"Please save 10th Academic Details (Candidate Name and Hall Ticket Number) before uploading files.");
		}
		return list.get(0);
	}

	private String buildSSCUploadSubDir(SSCAcademicDetailsEntity academic, String subFolder) {
		String candidateName = sanitizeFolderSegment(academic.getCandidateName());
		String hallTicketNo = sanitizeFolderSegment(academic.getHallTicketNo());

		if (candidateName.isEmpty() || hallTicketNo.isEmpty()) {
			throw new FileHandlingException(
					"Candidate Name and Hall Ticket Number are required in 10th Academic Details before uploading files.");
		}

		String baseFolder = "educationDocs/10th/" + hallTicketNo + "_" + candidateName;
		if (subFolder == null || subFolder.isBlank()) {
			return baseFolder;
		}
		String cleanSubFolder = subFolder.replace("\\", "/").replaceAll("^/+|/+$", "");
		return baseFolder + "/" + cleanSubFolder;
	}

	private String sanitizeFolderSegment(String value) {
		if (value == null || value.isBlank()) {
			return "";
		}
		return value.trim().replaceAll("[^a-zA-Z0-9]+", "_").replaceAll("^_+|_+$", "");
	}

	private SSCPhotoDTO mapToPhotoDTO(SSCPhotoEntity entity) {
		String filePath = entity.getFilePath() != null
				? filePreviewController.toPreviewUrl(entity.getFilePath())
				: ("/ssc/photo/view/" + entity.getId());
		return new SSCPhotoDTO(
				entity.getId(),
				entity.getTitle(),
				entity.getFileName(),
				filePath,
				entity.getFileType(),
				entity.getUploadDate());
	}

}
