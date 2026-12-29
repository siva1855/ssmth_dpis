package com.ssmth.dpis.educationjob.service;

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
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.common.exception.FileHandlingException;
import com.ssmth.dpis.common.filehandling.FilePreviewController;
import com.ssmth.dpis.common.filehandling.FileUploadController;
import com.ssmth.dpis.common.util.CommonUtils;
import com.ssmth.dpis.educationjob.dto.SSCAcademicDetailsDTO;
import com.ssmth.dpis.educationjob.dto.SSCCertificateDTO;
import com.ssmth.dpis.educationjob.dto.SSCClassmateDTO;
import com.ssmth.dpis.educationjob.dto.SSCPhotoDTO;
import com.ssmth.dpis.educationjob.entity.CertificateTypeMstEntity;
import com.ssmth.dpis.educationjob.entity.SSCAcademicDetailsEntity;
import com.ssmth.dpis.educationjob.entity.SSCAcademicDetailsLogEntity;
import com.ssmth.dpis.educationjob.entity.SSCCertificateEntity;
import com.ssmth.dpis.educationjob.entity.SSCCertificateLogEntity;
import com.ssmth.dpis.educationjob.entity.SSCClassmateEntity;
import com.ssmth.dpis.educationjob.entity.SSCClassmateLogEntity;
import com.ssmth.dpis.educationjob.entity.SSCPhotoEntity;
import com.ssmth.dpis.educationjob.entity.SSCPhotoLogEntity;
import com.ssmth.dpis.educationjob.repository.CertificateTypeMstRepository;
import com.ssmth.dpis.educationjob.repository.SSCAcademicDetailsLogRepository;
import com.ssmth.dpis.educationjob.repository.SSCAcademicDetailsRepository;
import com.ssmth.dpis.educationjob.repository.SSCCertificateLogRepository;
import com.ssmth.dpis.educationjob.repository.SSCCertificateRepository;
import com.ssmth.dpis.educationjob.repository.SSCClassmateLogRepository;
import com.ssmth.dpis.educationjob.repository.SSCClassmateRepository;
import com.ssmth.dpis.educationjob.repository.SSCPhotoLogRepository;
import com.ssmth.dpis.educationjob.repository.SSCPhotoRepository;

@Service
@Transactional
public class SSCEntryService {

	private static final Logger logger = LoggerFactory.getLogger(SSCEntryService.class);
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

	private static final String LOG_TYPE_EDIT = "EDIT";
	private static final String LOG_TYPE_DELETE = "DELETE";

	@Autowired
	private CertificateTypeMstRepository certTypeMstRepo;

	@Autowired
	private SSCAcademicDetailsRepository academicRepo;

	@Autowired
	private SSCAcademicDetailsLogRepository academicLogRepo;

	@Autowired
	private SSCCertificateRepository certRepo;

	@Autowired
	private SSCCertificateLogRepository certLogRepo;

	@Autowired
	private SSCClassmateRepository classmateRepo;

	@Autowired
	private SSCClassmateLogRepository classmateLogRepo;

	@Autowired
	private SSCPhotoRepository photoRepo;

	@Autowired
	private SSCPhotoLogRepository photoLogRepo;

	@Autowired
	private FileUploadController fileUploadController;

	@Autowired
	private FilePreviewController filePreviewController;

	public List<CertificateTypeMstEntity> getSSCCertificatesList(String certType) {
		return certTypeMstRepo.findAllByActiveFlgTrueAndCertificateType(certType);
	}

	/* ================================================================
	   TAB 1 – Academic Details Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public SSCAcademicDetailsDTO getAcademicDetailsForUser(String userId) {
		List<SSCAcademicDetailsEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = academicRepo.findByAddedByAndActiveFlgTrueOrderByIdDesc(userId);
		} else {
			list = academicRepo.findAllByActiveFlgTrueOrderByIdDesc();
		}
		if (list == null || list.isEmpty()) {
			return null;
		}
		return mapToAcademicDTO(list.get(0));
	}

	@Transactional(readOnly = true)
	public SSCAcademicDetailsDTO getAcademicDetailsById(Long id) {
		return academicRepo.findByIdAndActiveFlgTrue(id).map(this::mapToAcademicDTO).orElse(null);
	}

	public SSCAcademicDetailsDTO saveAcademicDetails(SSCAcademicDetailsDTO dto, String userId) {
		logger.info("Saving academic details: {}", dto);
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		SSCAcademicDetailsEntity entity = null;
		if (dto.getId() != null) {
			entity = academicRepo.findByIdAndActiveFlgTrue(dto.getId()).orElse(null);
		}
		// Enforce single active academic record per user
		if (entity == null && userId != null && !userId.isBlank()) {
			List<SSCAcademicDetailsEntity> existingList = academicRepo.findByAddedByAndActiveFlgTrueOrderByIdDesc(userId);
			if (existingList != null && !existingList.isEmpty()) {
				entity = existingList.get(0);
			}
		}

		if (entity != null) {
			// Maintain audit log with pre-edit snapshot
			logAcademicDetails(entity, LOG_TYPE_EDIT, userId, now, clientIp);
		} else {
			entity = new SSCAcademicDetailsEntity();
			entity.setCreatedDate(now);
			if (userId != null && !userId.isBlank()) {
				entity.setAddedBy(userId);
			}
		}

		entity.setCandidateName(dto.getCandidateName());
		entity.setCandidateFatherName(dto.getCandidateFatherName());
		entity.setCandidateMotherName(dto.getCandidateMotherName());
		entity.setGender(dto.getGender());
		entity.setDateOfBirth(dto.getDateOfBirth());
		entity.setSscPassedExamination(dto.getSscPassedExamination());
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

		entity.setActiveFlg(true);
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);

		SSCAcademicDetailsEntity saved = academicRepo.save(entity);
		return mapToAcademicDTO(saved);
	}

	private void logAcademicDetails(SSCAcademicDetailsEntity source, String logType, String loggedBy,
			LocalDateTime logTimestamp, String logIp) {
		SSCAcademicDetailsLogEntity log = new SSCAcademicDetailsLogEntity();
		log.setRefId(source.getId());
		log.setCandidateName(source.getCandidateName());
		log.setCandidateFatherName(source.getCandidateFatherName());
		log.setCandidateMotherName(source.getCandidateMotherName());
		log.setGender(source.getGender());
		log.setDateOfBirth(source.getDateOfBirth());
		log.setSscPassedExamination(source.getSscPassedExamination());
		log.setHallTicketNo(source.getHallTicketNo());
		log.setBatchYear(source.getBatchYear());
		log.setPassType(source.getPassType());
		log.setDivision(source.getDivision());
		log.setSchoolName(source.getSchoolName());
		log.setSchoolAddress(source.getSchoolAddress());
		log.setTotalMarks(source.getTotalMarks());
		log.setObtainedMarks(source.getObtainedMarks());
		log.setPercentage(source.getPercentage());
		log.setActiveFlg(source.isActiveFlg());
		log.setAddedBy(source.getAddedBy());
		log.setCreatedDate(source.getCreatedDate());
		log.setUpdatedDate(source.getUpdatedDate());
		log.setUserIPAddress(source.getUserIPAddress());
		log.setLogType(logType);
		log.setLogTimestamp(logTimestamp);
		log.setLoggedBy(loggedBy);
		log.setLogUserIpAdrs(logIp);
		academicLogRepo.save(log);
	}

	private SSCAcademicDetailsDTO mapToAcademicDTO(SSCAcademicDetailsEntity entity) {
		return new SSCAcademicDetailsDTO(
				entity.getId(),
				entity.getCandidateName(),
				entity.getCandidateFatherName(),
				entity.getCandidateMotherName(),
				entity.getGender(),
				entity.getDateOfBirth(),
				entity.getSscPassedExamination(),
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
			list = certRepo.findByAddedByAndActiveFlgTrueOrderByIdDesc(userId);
		} else {
			list = certRepo.findAllByActiveFlgTrueOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToCertificateDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCCertificateDTO getCertificateById(Long id) {
		return certRepo.findByIdAndActiveFlgTrue(id).map(this::mapToCertificateDTO).orElse(null);
	}

	@Transactional(readOnly = true)
	public SSCCertificateEntity getCertificateEntity(Long id) {
		return certRepo.findByIdAndActiveFlgTrue(id).orElse(null);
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
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		SSCCertificateEntity entity;
		if (!isNew) {
			entity = certRepo.findByIdAndActiveFlgTrue(id)
					.orElseThrow(() -> new IllegalArgumentException("Certificate record not found for id: " + id));
			// Maintain audit log with pre-edit snapshot
			logCertificate(entity, LOG_TYPE_EDIT, userId, now, clientIp);
		} else {
			entity = new SSCCertificateEntity();
			entity.setCreatedDate(now);
			if (userId != null && !userId.isBlank()) {
				entity.setAddedBy(userId);
			}
		}

		SSCAcademicDetailsEntity academic = getLatestAcademicDetails(userId);
		if (academic.getHallTicketNo() == null || academic.getHallTicketNo().isBlank()) {
			throw new FileHandlingException(
					"Hall Ticket Number is required in 10th Academic Details before saving certificates.");
		}
		entity.setHallticketNo(academic.getHallTicketNo());

		if (dto.getCertificateTypeId() != null) {
			Optional<CertificateTypeMstEntity> certTypeOpt = certTypeMstRepo.findById(dto.getCertificateTypeId());
			if (certTypeOpt.isPresent()) {
				entity.setCertificateTypeName(certTypeOpt.get().getCertificateName());
			}
		} else if (dto.getCertificateTypeName() != null && !dto.getCertificateTypeName().isBlank()) {
			entity.setCertificateTypeName(dto.getCertificateTypeName());
		}

		if (file != null && !file.isEmpty()) {
			try {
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
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);

		SSCCertificateEntity saved = certRepo.save(entity);
		return mapToCertificateDTO(saved);
	}

	public void deleteCertificate(Long id, String userId) {
		logger.info("Soft deleting certificate id: {}", id);
		SSCCertificateEntity entity = certRepo.findByIdAndActiveFlgTrue(id).orElse(null);
		if (entity == null) {
			logger.warn("Active certificate record not found for soft delete id: {}", id);
			return;
		}
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		// Maintain audit log before soft delete (keep physical file for audit)
		logCertificate(entity, LOG_TYPE_DELETE, userId, now, clientIp);

		entity.setActiveFlg(false);
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);
		certRepo.save(entity);
	}

	private void logCertificate(SSCCertificateEntity source, String logType, String loggedBy,
			LocalDateTime logTimestamp, String logIp) {
		SSCCertificateLogEntity log = new SSCCertificateLogEntity();
		log.setRefId(source.getId());
		log.setHallticketNo(source.getHallticketNo());
		log.setCertificateTypeName(source.getCertificateTypeName());
		log.setFileType(source.getFileType());
		log.setFileSize(source.getFileSize());
		log.setFilePath(source.getFilePath());
		log.setActiveFlg(source.isActiveFlg());
		log.setAddedBy(source.getAddedBy());
		log.setCreatedDate(source.getCreatedDate());
		log.setUpdatedDate(source.getUpdatedDate());
		log.setUserIPAddress(source.getUserIPAddress());
		log.setLogType(logType);
		log.setLogTimestamp(logTimestamp);
		log.setLoggedBy(loggedBy);
		log.setLogUserIpAdrs(logIp);
		certLogRepo.save(log);
	}

	private Integer resolveCertificateTypeId(String certificateTypeName) {
		if (certificateTypeName == null || certificateTypeName.isBlank()) {
			return null;
		}
		return getSSCCertificatesList("SSC").stream()
				.filter(c -> certificateTypeName.equalsIgnoreCase(c.getCertificateName()))
				.map(CertificateTypeMstEntity::getCertificateId)
				.findFirst()
				.orElse(null);
	}

	private SSCCertificateDTO mapToCertificateDTO(SSCCertificateEntity entity) {
		String filePath = entity.getFilePath() != null
				? filePreviewController.toPreviewUrl(entity.getFilePath())
				: ("/ssc/certificate/view/" + entity.getId());
		LocalDateTime timestamp = entity.getUpdatedDate() != null ? entity.getUpdatedDate() : entity.getCreatedDate();
		String uploadDate = timestamp != null ? timestamp.format(DATE_FORMATTER) : null;
		SSCCertificateDTO dto = new SSCCertificateDTO(
				entity.getId(),
				resolveCertificateTypeId(entity.getCertificateTypeName()),
				entity.getCertificateTypeName(),
				extractFileName(entity.getFilePath()),
				filePath,
				entity.getFileType(),
				uploadDate);
		dto.setHallticketNo(entity.getHallticketNo());
		return dto;
	}

	/* ================================================================
	   TAB 3 – Classmate Details Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public List<SSCClassmateDTO> getClassmateList(String userId) {
		List<SSCClassmateEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = classmateRepo.findByAddedByAndActiveFlgTrueOrderByIdDesc(userId);
		} else {
			list = classmateRepo.findAllByActiveFlgTrueOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToClassmateDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCClassmateDTO getClassmateById(Long id) {
		return classmateRepo.findByIdAndActiveFlgTrue(id).map(this::mapToClassmateDTO).orElse(null);
	}

	public SSCClassmateDTO saveClassmate(SSCClassmateDTO dto, String userId) {
		logger.info("Saving classmate: {}", dto);
		Long id = dto.getId() != null ? dto.getId() : dto.getCmId();
		boolean isNew = (id == null);
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		SSCClassmateEntity entity;
		if (!isNew) {
			entity = classmateRepo.findByIdAndActiveFlgTrue(id)
					.orElseThrow(() -> new IllegalArgumentException("Classmate record not found for id: " + id));
			// Maintain audit log with pre-edit snapshot
			logClassmate(entity, LOG_TYPE_EDIT, userId, now, clientIp);
		} else {
			entity = new SSCClassmateEntity();
			entity.setCreatedDate(now);
			if (userId != null && !userId.isBlank()) {
				entity.setAddedBy(userId);
			}
		}

		// Populate relation hall ticket number from latest academic details if not provided
		String relHtNo = dto.getRelationHallticketNo();
		if (relHtNo == null || relHtNo.isBlank()) {
			SSCAcademicDetailsEntity academic = getLatestAcademicDetails(userId);
			relHtNo = academic.getHallTicketNo();
		}
		entity.setRelationHallticketNo(relHtNo);
		entity.setClassmateHallticketNo(dto.getHallTicketNo());
		entity.setName(dto.getName());
		entity.setMobile(dto.getMobile());
		entity.setGender(dto.getGender());
		entity.setPresentCommAdrs(dto.getPresentCommAdrs());
		entity.setPresentOccupation(dto.getPresentOccupation());
		entity.setAlive(dto.getIsAlive() == null || dto.getIsAlive());
		entity.setActiveFlg(true);
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);

		SSCClassmateEntity saved = classmateRepo.save(entity);
		return mapToClassmateDTO(saved);
	}

	public void deleteClassmate(Long id, String userId) {
		logger.info("Soft deleting classmate id: {}", id);
		SSCClassmateEntity entity = classmateRepo.findByIdAndActiveFlgTrue(id).orElse(null);
		if (entity == null) {
			logger.warn("Active classmate record not found for soft delete id: {}", id);
			return;
		}
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		// Maintain audit log before soft delete
		logClassmate(entity, LOG_TYPE_DELETE, userId, now, clientIp);

		entity.setActiveFlg(false);
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);
		classmateRepo.save(entity);
	}

	private void logClassmate(SSCClassmateEntity source, String logType, String loggedBy,
			LocalDateTime logTimestamp, String logIp) {
		SSCClassmateLogEntity log = new SSCClassmateLogEntity();
		log.setRefId(source.getId());
		log.setRelationHallticketNo(source.getRelationHallticketNo());
		log.setClassmateHallticketNo(source.getClassmateHallticketNo());
		log.setName(source.getName());
		log.setMobile(source.getMobile());
		log.setGender(source.getGender());
		log.setPresentCommAdrs(source.getPresentCommAdrs());
		log.setPresentOccupation(source.getPresentOccupation());
		log.setAlive(source.isAlive());
		log.setActiveFlg(source.isActiveFlg());
		log.setAddedBy(source.getAddedBy());
		log.setCreatedDate(source.getCreatedDate());
		log.setUpdatedDate(source.getUpdatedDate());
		log.setUserIPAddress(source.getUserIPAddress());
		log.setLogType(logType);
		log.setLogTimestamp(logTimestamp);
		log.setLoggedBy(loggedBy);
		log.setLogUserIpAdrs(logIp);
		classmateLogRepo.save(log);
	}

	private SSCClassmateDTO mapToClassmateDTO(SSCClassmateEntity entity) {
		return new SSCClassmateDTO(
				entity.getId(),
				entity.getRelationHallticketNo(),
				entity.getClassmateHallticketNo(),
				entity.getName(),
				entity.getMobile(),
				entity.getGender(),
				entity.getPresentCommAdrs(),
				entity.getPresentOccupation(),
				entity.isAlive());
	}

	/* ================================================================
	   TAB 4 – Photo Operations
	   ================================================================ */

	@Transactional(readOnly = true)
	public List<SSCPhotoDTO> getPhotoList(String userId) {
		List<SSCPhotoEntity> list;
		if (userId != null && !userId.isBlank()) {
			list = photoRepo.findByAddedByAndActiveFlgTrueOrderByIdDesc(userId);
		} else {
			list = photoRepo.findAllByActiveFlgTrueOrderByIdDesc();
		}
		if (list == null) {
			return new ArrayList<>();
		}
		return list.stream().map(this::mapToPhotoDTO).collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public SSCPhotoDTO getPhotoById(Long id) {
		return photoRepo.findByIdAndActiveFlgTrue(id).map(this::mapToPhotoDTO).orElse(null);
	}

	@Transactional(readOnly = true)
	public SSCPhotoEntity getPhotoEntity(Long id) {
		return photoRepo.findByIdAndActiveFlgTrue(id).orElse(null);
	}

	public byte[] getPhotoFileBytes(SSCPhotoEntity entity) {
		if (entity == null || entity.getFilePath() == null || entity.getFilePath().isBlank()) {
			return null;
		}
		try {
			return filePreviewController.getFileBytes(entity.getFilePath());
		} catch (FileHandlingException e) {
			logger.warn("Unable to load file bytes for photo id {}: {}", entity.getId(), e.getMessage());
			return null;
		}
	}

	public SSCPhotoDTO savePhoto(SSCPhotoDTO dto, MultipartFile file, String userId) {
		logger.info("Saving photo: {}", dto);
		Long id = dto.getId() != null ? dto.getId() : dto.getPhotoId();
		boolean isNew = (id == null);
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		SSCPhotoEntity entity;
		if (!isNew) {
			entity = photoRepo.findByIdAndActiveFlgTrue(id)
					.orElseThrow(() -> new IllegalArgumentException("Photo record not found for id: " + id));
			// Maintain audit log with pre-edit snapshot
			logPhoto(entity, LOG_TYPE_EDIT, userId, now, clientIp);
		} else {
			entity = new SSCPhotoEntity();
			entity.setCreatedDate(now);
			if (userId != null && !userId.isBlank()) {
				entity.setAddedBy(userId);
			}
		}

		SSCAcademicDetailsEntity academic = getLatestAcademicDetails(userId);
		if (academic.getHallTicketNo() == null || academic.getHallTicketNo().isBlank()) {
			throw new FileHandlingException(
					"Hall Ticket Number is required in 10th Academic Details before saving photos.");
		}
		entity.setRelationHallticketNo(academic.getHallTicketNo());
		entity.setTitle(dto.getTitle());

		if (file != null && !file.isEmpty()) {
			try {
				String uploadSubDir = buildSSCUploadSubDir(academic, "classmatePhotos");
				String filePrefix = (dto.getTitle() != null && !dto.getTitle().isBlank())
						? dto.getTitle()
						: "photo";
				String relativePath = fileUploadController.uploadFile(file, uploadSubDir, filePrefix);
				entity.setFileType(file.getContentType());
				entity.setFileSize(file.getSize());
				entity.setFilePath(relativePath);
			} catch (FileHandlingException e) {
				logger.warn("Photo upload validation/handling failed: {}", e.getMessage());
				throw e;
			}
		}

		entity.setActiveFlg(true);
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);

		SSCPhotoEntity saved = photoRepo.save(entity);
		return mapToPhotoDTO(saved);
	}

	public void deletePhoto(Long id, String userId) {
		logger.info("Soft deleting photo id: {}", id);
		SSCPhotoEntity entity = photoRepo.findByIdAndActiveFlgTrue(id).orElse(null);
		if (entity == null) {
			logger.warn("Active photo record not found for soft delete id: {}", id);
			return;
		}
		LocalDateTime now = LocalDateTime.now();
		String clientIp = CommonUtils.getClientIpAddress();

		// Maintain audit log before soft delete (keep physical file for audit)
		logPhoto(entity, LOG_TYPE_DELETE, userId, now, clientIp);

		entity.setActiveFlg(false);
		entity.setUpdatedDate(now);
		entity.setUserIPAddress(clientIp);
		photoRepo.save(entity);
	}

	private void logPhoto(SSCPhotoEntity source, String logType, String loggedBy,
			LocalDateTime logTimestamp, String logIp) {
		SSCPhotoLogEntity log = new SSCPhotoLogEntity();
		log.setRefId(source.getId());
		log.setRelationHallticketNo(source.getRelationHallticketNo());
		log.setTitle(source.getTitle());
		log.setFileType(source.getFileType());
		log.setFileSize(source.getFileSize());
		log.setFilePath(source.getFilePath());
		log.setActiveFlg(source.isActiveFlg());
		log.setAddedBy(source.getAddedBy());
		log.setCreatedDate(source.getCreatedDate());
		log.setUpdatedDate(source.getUpdatedDate());
		log.setUserIPAddress(source.getUserIPAddress());
		log.setLogType(logType);
		log.setLogTimestamp(logTimestamp);
		log.setLoggedBy(loggedBy);
		log.setLogUserIpAdrs(logIp);
		photoLogRepo.save(log);
	}

	private SSCAcademicDetailsEntity getLatestAcademicDetails(String userId) {
		List<SSCAcademicDetailsEntity> list = null;
		if (userId != null && !userId.isBlank()) {
			list = academicRepo.findByAddedByAndActiveFlgTrueOrderByIdDesc(userId);
		}
		if (list == null || list.isEmpty()) {
			list = academicRepo.findAllByActiveFlgTrueOrderByIdDesc();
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
		LocalDateTime timestamp = entity.getUpdatedDate() != null ? entity.getUpdatedDate() : entity.getCreatedDate();
		String uploadDate = timestamp != null ? timestamp.format(DATE_FORMATTER) : null;
		SSCPhotoDTO dto = new SSCPhotoDTO(
				entity.getId(),
				entity.getTitle(),
				extractFileName(entity.getFilePath()),
				filePath,
				entity.getFileType(),
				uploadDate);
		dto.setRelationHallticketNo(entity.getRelationHallticketNo());
		return dto;
	}

}
