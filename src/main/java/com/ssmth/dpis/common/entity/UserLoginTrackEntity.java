package com.ssmth.dpis.common.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;


@Entity
@Table(name = "dpis_adm_user_login_track")
public class UserLoginTrackEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_login_track_seq")
	@SequenceGenerator(name = "user_login_track_seq", sequenceName = "user_login_track_seq", allocationSize = 1)
	@Column(name = "id") 
	private Long id;
	
	@Column(name = "user_name")
	private String userName;

	@Column(name = "from_ip")
	private String fromIp;

	@Column(name = "login_status")
	private String loginStatus;

	@Column(name = "login_date")
	private Instant loginDate = Instant.now();

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getFromIp() {
		return fromIp;
	}

	public void setFromIp(String fromIp) {
		this.fromIp = fromIp;
	}

	public String getLoginStatus() {
		return loginStatus;
	}

	public void setLoginStatus(String loginStatus) {
		this.loginStatus = loginStatus;
	}

	public Instant getLoginDate() {
		return loginDate;
	}

	public void setLoginDate(Instant loginDate) {
		this.loginDate = loginDate;
	}
	
	

}
