package com.ssmth.dpis.educationjob.dto;

import java.io.Serializable;

import org.springframework.web.multipart.MultipartFile;

public class SSCCertificateDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private Long certId;
	private String hallticketNo;
	private Integer certificateTypeId;
	private String certificateTypeName;
	private String fileName;
	private String filePath;
	private String fileType;
	private String uploadDate;
	private MultipartFile certificateFile;

	public SSCCertificateDTO() {
		super();
	}

	public SSCCertificateDTO(Long id, Integer certificateTypeId, String certificateTypeName, String fileName,
			String filePath, String fileType, String uploadDate) {
		super();
		this.id = id;
		this.certId = id;
		this.certificateTypeId = certificateTypeId;
		this.certificateTypeName = certificateTypeName;
		this.fileName = fileName;
		this.filePath = filePath;
		this.fileType = fileType;
		this.uploadDate = uploadDate;
	}

	public Long getId() {
		return id != null ? id : certId;
	}

	public void setId(Long id) {
		this.id = id;
		if (this.certId == null) {
			this.certId = id;
		}
	}

	public Long getCertId() {
		return certId != null ? certId : id;
	}

	public void setCertId(Long certId) {
		this.certId = certId;
		if (this.id == null) {
			this.id = certId;
		}
	}

	public String getHallticketNo() {
		return hallticketNo;
	}

	public void setHallticketNo(String hallticketNo) {
		this.hallticketNo = hallticketNo;
	}

	public Integer getCertificateTypeId() {
		return certificateTypeId;
	}

	public void setCertificateTypeId(Integer certificateTypeId) {
		this.certificateTypeId = certificateTypeId;
	}

	public String getCertificateTypeName() {
		return certificateTypeName;
	}

	public void setCertificateTypeName(String certificateTypeName) {
		this.certificateTypeName = certificateTypeName;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public String getUploadDate() {
		return uploadDate;
	}

	public void setUploadDate(String uploadDate) {
		this.uploadDate = uploadDate;
	}

	public MultipartFile getCertificateFile() {
		return certificateFile;
	}

	public void setCertificateFile(MultipartFile certificateFile) {
		this.certificateFile = certificateFile;
	}

	@Override
	public String toString() {
		return "SSCCertificateDTO [id=" + id + ", certId=" + certId + ", certificateTypeId=" + certificateTypeId
				+ ", certificateTypeName=" + certificateTypeName + ", fileName=" + fileName + ", filePath=" + filePath
				+ ", fileType=" + fileType + ", uploadDate=" + uploadDate + "]";
	}

}
