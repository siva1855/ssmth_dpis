package com.ssmth.dpis.educationjob.dto;

import java.io.Serializable;

import org.springframework.web.multipart.MultipartFile;

public class SSCPhotoDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private Long photoId;
	private String relationHallticketNo;
	private String title;
	private String fileName;
	private String filePath;
	private String fileType;
	private String uploadDate;
	private MultipartFile photoFile;

	public SSCPhotoDTO() {
		super();
	}

	public SSCPhotoDTO(Long id, String title, String fileName, String filePath, String fileType, String uploadDate) {
		super();
		this.id = id;
		this.photoId = id;
		this.title = title;
		this.fileName = fileName;
		this.filePath = filePath;
		this.fileType = fileType;
		this.uploadDate = uploadDate;
	}

	public Long getId() {
		return id != null ? id : photoId;
	}

	public void setId(Long id) {
		this.id = id;
		if (this.photoId == null) {
			this.photoId = id;
		}
	}

	public Long getPhotoId() {
		return photoId != null ? photoId : id;
	}

	public void setPhotoId(Long photoId) {
		this.photoId = photoId;
		if (this.id == null) {
			this.id = photoId;
		}
	}

	public String getRelationHallticketNo() {
		return relationHallticketNo;
	}

	public void setRelationHallticketNo(String relationHallticketNo) {
		this.relationHallticketNo = relationHallticketNo;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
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

	public MultipartFile getPhotoFile() {
		return photoFile;
	}

	public void setPhotoFile(MultipartFile photoFile) {
		this.photoFile = photoFile;
	}

	@Override
	public String toString() {
		return "SSCPhotoDTO [id=" + id + ", photoId=" + photoId + ", title=" + title + ", fileName=" + fileName
				+ ", filePath=" + filePath + ", fileType=" + fileType + ", uploadDate=" + uploadDate + "]";
	}

}
