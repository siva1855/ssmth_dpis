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
@Table(name = "dpis_edu_ssc_academic_details_log")
public class SSCAcademicDetailsLogEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "log_id")
	private Long logId;

	@Column(name = "ref_id", nullable = false)
	private Long refId;

	@Column(name = "cand_name", length = 100, nullable = false)
	private String candidateName;

	@Column(name = "cand_father_name", length = 100, nullable = false)
	private String candidateFatherName;

	@Column(name = "cand_mother_name", length = 100, nullable = false)
	private String candidateMotherName;

	@Column(name = "gender", length = 10, nullable = false)
	private String gender;

	@Column(name = "dob", length = 20, nullable = false)
	private String dateOfBirth;

	@Column(name = "ssc_exam", length = 20, nullable = false)
	private String sscPassedExamination;

	@Column(name = "ht_no", length = 50, nullable = false)
	private String hallTicketNo;

	@Column(name = "batch_year", length = 20, nullable = false)
	private String batchYear;

	@Column(name = "pass_type", length = 30, nullable = false)
	private String passType;

	@Column(name = "division", length = 30, nullable = false)
	private String division;

	@Column(name = "school_name", length = 200, nullable = false)
	private String schoolName;

	@Column(name = "school_adrs", length = 500, nullable = false)
	private String schoolAddress;

	@Column(name = "total_marks")
	private Integer totalMarks;

	@Column(name = "obtained_marks")
	private Integer obtainedMarks;

	@Column(name = "percentage")
	private Double percentage;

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

	public String getCandidateName() {
		return candidateName;
	}

	public void setCandidateName(String candidateName) {
		this.candidateName = candidateName;
	}

	public String getCandidateFatherName() {
		return candidateFatherName;
	}

	public void setCandidateFatherName(String candidateFatherName) {
		this.candidateFatherName = candidateFatherName;
	}

	public String getCandidateMotherName() {
		return candidateMotherName;
	}

	public void setCandidateMotherName(String candidateMotherName) {
		this.candidateMotherName = candidateMotherName;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getSscPassedExamination() {
		return sscPassedExamination;
	}

	public void setSscPassedExamination(String sscPassedExamination) {
		this.sscPassedExamination = sscPassedExamination;
	}

	public String getHallTicketNo() {
		return hallTicketNo;
	}

	public void setHallTicketNo(String hallTicketNo) {
		this.hallTicketNo = hallTicketNo;
	}

	public String getBatchYear() {
		return batchYear;
	}

	public void setBatchYear(String batchYear) {
		this.batchYear = batchYear;
	}

	public String getPassType() {
		return passType;
	}

	public void setPassType(String passType) {
		this.passType = passType;
	}

	public String getDivision() {
		return division;
	}

	public void setDivision(String division) {
		this.division = division;
	}

	public String getSchoolName() {
		return schoolName;
	}

	public void setSchoolName(String schoolName) {
		this.schoolName = schoolName;
	}

	public String getSchoolAddress() {
		return schoolAddress;
	}

	public void setSchoolAddress(String schoolAddress) {
		this.schoolAddress = schoolAddress;
	}

	public Integer getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(Integer totalMarks) {
		this.totalMarks = totalMarks;
	}

	public Integer getObtainedMarks() {
		return obtainedMarks;
	}

	public void setObtainedMarks(Integer obtainedMarks) {
		this.obtainedMarks = obtainedMarks;
	}

	public Double getPercentage() {
		return percentage;
	}

	public void setPercentage(Double percentage) {
		this.percentage = percentage;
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
