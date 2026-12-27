package com.ssmth.dpis.educationjob.dto;

import java.io.Serializable;

public class SSCClassmateDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private Long cmId;
	private String relationHallticketNo;
	private String hallTicketNo;
	private String name;
	private String mobile;
	private String gender;
	private String presentCommAdrs;
	private String presentOccupation;
	private Boolean isAlive = Boolean.TRUE;

	public SSCClassmateDTO() {
		super();
	}

	public SSCClassmateDTO(Long id, String relationHallticketNo, String hallTicketNo, String name, String mobile,
			String gender, String presentCommAdrs, String presentOccupation, Boolean isAlive) {
		super();
		this.id = id;
		this.cmId = id;
		this.relationHallticketNo = relationHallticketNo;
		this.hallTicketNo = hallTicketNo;
		this.name = name;
		this.mobile = mobile;
		this.gender = gender;
		this.presentCommAdrs = presentCommAdrs;
		this.presentOccupation = presentOccupation;
		this.isAlive = isAlive;
	}

	public Long getId() {
		return id != null ? id : cmId;
	}

	public void setId(Long id) {
		this.id = id;
		if (this.cmId == null) {
			this.cmId = id;
		}
	}

	public Long getCmId() {
		return cmId != null ? cmId : id;
	}

	public void setCmId(Long cmId) {
		this.cmId = cmId;
		if (this.id == null) {
			this.id = cmId;
		}
	}

	public String getRelationHallticketNo() {
		return relationHallticketNo;
	}

	public void setRelationHallticketNo(String relationHallticketNo) {
		this.relationHallticketNo = relationHallticketNo;
	}

	public String getHallTicketNo() {
		return hallTicketNo;
	}

	public void setHallTicketNo(String hallTicketNo) {
		this.hallTicketNo = hallTicketNo;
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

	public Boolean getIsAlive() {
		return isAlive;
	}

	public void setIsAlive(Boolean isAlive) {
		this.isAlive = isAlive;
	}

	@Override
	public String toString() {
		return "SSCClassmateDTO [id=" + id + ", cmId=" + cmId + ", relationHallticketNo=" + relationHallticketNo
				+ ", hallTicketNo=" + hallTicketNo + ", name=" + name + ", mobile=" + mobile + ", gender=" + gender
				+ ", presentCommAdrs=" + presentCommAdrs + ", presentOccupation=" + presentOccupation + ", isAlive="
				+ isAlive + "]";
	}

}
