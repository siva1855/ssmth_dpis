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
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.common.controller.FileUploadController;
import com.ssmth.dpis.common.entity.CertificateTypeMstEntity;
import com.ssmth.dpis.common.repository.CertificateTypeMstRepository;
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
		SSCCertificateEntity entity = certRepo.findById(id).orElse(null);
		if (entity != null && (entity.getFileData() == null || entity.getFileData().length == 0)) {
			if (entity.getFilePath() != null) {
				try {
					byte[] bytes = fileUploadController.getFileBytes(entity.getFilePath());
					entity.setFileData(bytes);
				} catch (IOException ignored) {
				}
			}
		}
		return entity;
	}

	public SSCCertificateDTO saveCertificate(SSCCertificateDTO dto, MultipartFile file, String userId) {
		logger.info("Saving certificate: {}", dto);
		Long id = dto.getId() != null ? dto.getId() : dto.getCertId();
		SSCCertificateEntity entity;
		if (id != null) {
			entity = certRepo.findById(id).orElse(new SSCCertificateEntity());
		} else {
			entity = new SSCCertificateEntity();
		}

		if (dto.getCertificateTypeId() != null) {
			entity.setCertificateTypeId(dto.getCertificateTypeId());
			Optional<CertificateTypeMstEntity> certTypeOpt = certTypeMstRepo.findById(dto.getCertificateTypeId());
			if (certTypeOpt.isPresent()) {
				entity.setCertificateTypeName(certTypeOpt.get().getCertificateName());
			}
		}

		if (file != null && !file.isEmpty()) {
			try {
				// Store physical file into D:/upload_ssmth_dpis_docs/ssc/certificates
				String viewUrl = fileUploadController.storeFile(file, "ssc/certificates");
				entity.setFileName(file.getOriginalFilename());
				entity.setFileType(file.getContentType());
				entity.setFileSize(file.getSize());
				entity.setFileData(file.getBytes());
				entity.setFilePath(viewUrl);
				entity.setUploadDate(LocalDateTime.now().format(DATE_FORMATTER));
			} catch (IOException e) {
				logger.error("Error reading certificate file", e);
				throw new RuntimeException("Error processing certificate file", e);
			}
		}

		if (userId != null && !userId.isBlank()) {
			entity.setUserId(userId);
		}

		SSCCertificateEntity saved = certRepo.save(entity);
		return mapToCertificateDTO(saved);
	}

	public void deleteCertificate(Long id) {
		logger.info("Deleting certificate id: {}", id);
		certRepo.findById(id).ifPresent(entity -> {
			if (entity.getFilePath() != null) {
				fileUploadController.deletePhysicalFile(entity.getFilePath());
			}
		});
		certRepo.deleteById(id);
	}

	private SSCCertificateDTO mapToCertificateDTO(SSCCertificateEntity entity) {
		String filePath = entity.getFilePath() != null ? entity.getFilePath() : ("/ssc/certificate/view/" + entity.getId());
		return new SSCCertificateDTO(
				entity.getId(),
				entity.getCertificateTypeId(),
				entity.getCertificateTypeName(),
				entity.getFileName(),
				filePath,
				entity.getFileType(),
				entity.getUploadDate());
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
					byte[] bytes = fileUploadController.getFileBytes(entity.getFilePath());
					entity.setFileData(bytes);
				} catch (IOException ignored) {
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
				// Store physical file into D:/upload_ssmth_dpis_docs/ssc/photos
				String viewUrl = fileUploadController.storeFile(file, "ssc/photos");
				entity.setFileName(file.getOriginalFilename());
				entity.setFileType(file.getContentType());
				entity.setFileSize(file.getSize());
				entity.setFileData(file.getBytes());
				entity.setFilePath(viewUrl);
				entity.setUploadDate(LocalDateTime.now().format(DATE_FORMATTER));
			} catch (IOException e) {
				logger.error("Error reading photo file", e);
				throw new RuntimeException("Error processing photo file", e);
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
				fileUploadController.deletePhysicalFile(entity.getFilePath());
			}
		});
		photoRepo.deleteById(id);
	}

	private SSCPhotoDTO mapToPhotoDTO(SSCPhotoEntity entity) {
		String filePath = entity.getFilePath() != null ? entity.getFilePath() : ("/ssc/photo/view/" + entity.getId());
		return new SSCPhotoDTO(
				entity.getId(),
				entity.getTitle(),
				entity.getFileName(),
				filePath,
				entity.getFileType(),
				entity.getUploadDate());
	}

}
