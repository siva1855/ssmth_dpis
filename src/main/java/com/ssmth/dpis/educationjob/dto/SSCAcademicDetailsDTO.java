package com.ssmth.dpis.educationjob.dto;

import java.io.Serializable;

public class SSCAcademicDetailsDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String candidateName;
	private String dateOfBirth;
	private String hallTicketNo;
	private String batchYear;
	private String passType;
	private String division;
	private String schoolName;
	private String schoolAddress;
	private Integer totalMarks;
	private Integer obtainedMarks;
	private Double percentage;

	public SSCAcademicDetailsDTO() {
		super();
	}

	public SSCAcademicDetailsDTO(Long id, String candidateName, String dateOfBirth, String hallTicketNo,
			String batchYear, String passType, String division, String schoolName, String schoolAddress,
			Integer totalMarks, Integer obtainedMarks, Double percentage) {
		super();
		this.id = id;
		this.candidateName = candidateName;
		this.dateOfBirth = dateOfBirth;
		this.hallTicketNo = hallTicketNo;
		this.batchYear = batchYear;
		this.passType = passType;
		this.division = division;
		this.schoolName = schoolName;
		this.schoolAddress = schoolAddress;
		this.totalMarks = totalMarks;
		this.obtainedMarks = obtainedMarks;
		this.percentage = percentage;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCandidateName() {
		return candidateName;
	}

	public void setCandidateName(String candidateName) {
		this.candidateName = candidateName;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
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

	@Override
	public String toString() {
		return "SSCAcademicDetailsDTO [id=" + id + ", candidateName=" + candidateName + ", dateOfBirth=" + dateOfBirth
				+ ", hallTicketNo=" + hallTicketNo + ", batchYear=" + batchYear + ", passType=" + passType
				+ ", division=" + division + ", schoolName=" + schoolName + ", schoolAddress=" + schoolAddress
				+ ", totalMarks=" + totalMarks + ", obtainedMarks=" + obtainedMarks + ", percentage=" + percentage
				+ "]";
	}

}
