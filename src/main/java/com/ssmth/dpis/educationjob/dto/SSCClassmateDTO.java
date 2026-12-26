package com.ssmth.dpis.educationjob.dto;

import java.io.Serializable;

public class SSCClassmateDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private Long cmId;
	private String name;
	private String mobile;
	private String gender;

	public SSCClassmateDTO() {
		super();
	}

	public SSCClassmateDTO(Long id, String name, String mobile, String gender) {
		super();
		this.id = id;
		this.cmId = id;
		this.name = name;
		this.mobile = mobile;
		this.gender = gender;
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

	@Override
	public String toString() {
		return "SSCClassmateDTO [id=" + id + ", cmId=" + cmId + ", name=" + name + ", mobile=" + mobile + ", gender="
				+ gender + "]";
	}

}
