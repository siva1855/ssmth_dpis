package com.ssmth.dpis.educationjob.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dpis_edu_ssc_photos_log")
public class SSCPhotoLogEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "log_id")
	private Long logId;

	@Column(name = "ref_id", nullable = false)
	private Long refId;

	@Column(name = "rel_ht_no", length = 50, nullable = false)
	private String relationHallticketNo;

	@Column(name = "title", length = 150, nullable = false)
	private String title;

	@Column(name = "file_type", length = 100)
	private String fileType;

	@Column(name = "file_size")
	private Long fileSize;

	@Column(name = "file_path", length = 500)
	private String filePath;

	@Column(name = "active_flg")
	private boolean activeFlg;

	@Column(name = "added_by", length = 50)
	private String addedBy;

	@Column(name = "created_date")
	private LocalDateTime createdDate;

	@Column(name = "updated_date")
	private LocalDateTime updatedDate;

	@Column(name = "user_ip_adrs")
	private String userIPAddress;

	@Column(name = "log_type", length = 20, nullable = false)
	private String logType;

	@Column(name = "log_timestamp", nullable = false)
	private LocalDateTime logTimestamp;

	@Column(name = "logged_by", length = 50)
	private String loggedBy;

	@Column(name = "log_user_ip_adrs", length = 100)
	private String logUserIpAdrs;

	public Long getLogId() {
		return logId;
	}

	public void setLogId(Long logId) {
		this.logId = logId;
	}

	public Long getRefId() {
		return refId;
	}

	public void setRefId(Long refId) {
		this.refId = refId;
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

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public Long getFileSize() {
		return fileSize;
	}

	public void setFileSize(Long fileSize) {
		this.fileSize = fileSize;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public boolean isActiveFlg() {
		return activeFlg;
	}

	public void setActiveFlg(boolean activeFlg) {
		this.activeFlg = activeFlg;
	}

	public String getAddedBy() {
		return addedBy;
	}

	public void setAddedBy(String addedBy) {
		this.addedBy = addedBy;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
	}

	public String getUserIPAddress() {
		return userIPAddress;
	}

	public void setUserIPAddress(String userIPAddress) {
		this.userIPAddress = userIPAddress;
	}

	public String getLogType() {
		return logType;
	}

	public void setLogType(String logType) {
		this.logType = logType;
	}

	public LocalDateTime getLogTimestamp() {
		return logTimestamp;
	}

	public void setLogTimestamp(LocalDateTime logTimestamp) {
		this.logTimestamp = logTimestamp;
	}

	public String getLoggedBy() {
		return loggedBy;
	}

	public void setLoggedBy(String loggedBy) {
		this.loggedBy = loggedBy;
	}

	public String getLogUserIpAdrs() {
		return logUserIpAdrs;
	}

	public void setLogUserIpAdrs(String logUserIpAdrs) {
		this.logUserIpAdrs = logUserIpAdrs;
	}

}
