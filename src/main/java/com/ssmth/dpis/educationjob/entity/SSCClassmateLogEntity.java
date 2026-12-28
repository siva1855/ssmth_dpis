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
@Table(name = "dpis_edu_ssc_classmates_log")
public class SSCClassmateLogEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "log_id")
	private Long logId;

	@Column(name = "ref_id", nullable = false)
	private Long refId;

	@Column(name = "rel_ht_no", length = 50, nullable = false)
	private String relationHallticketNo;

	@Column(name = "classmate_ht_no", length = 50, nullable = false)
	private String classmateHallticketNo;

	@Column(name = "name", length = 100, nullable = false)
	private String name;

	@Column(name = "mobile", length = 15, nullable = false)
	private String mobile;

	@Column(name = "gender", length = 15, nullable = false)
	private String gender;

	@Column(name = "present_comm_adrs", columnDefinition = "TEXT", nullable = false)
	private String presentCommAdrs;

	@Column(name = "present_occupation", columnDefinition = "TEXT", nullable = false)
	private String presentOccupation;

	@Column(name = "is_alive", nullable = false)
	private boolean isAlive;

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

	public String getClassmateHallticketNo() {
		return classmateHallticketNo;
	}

	public void setClassmateHallticketNo(String classmateHallticketNo) {
		this.classmateHallticketNo = classmateHallticketNo;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getPresentCommAdrs() {
		return presentCommAdrs;
	}

	public void setPresentCommAdrs(String presentCommAdrs) {
		this.presentCommAdrs = presentCommAdrs;
	}

	public String getPresentOccupation() {
		return presentOccupation;
	}

	public void setPresentOccupation(String presentOccupation) {
		this.presentOccupation = presentOccupation;
	}

	public boolean isAlive() {
		return isAlive;
	}

	public void setAlive(boolean isAlive) {
		this.isAlive = isAlive;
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
