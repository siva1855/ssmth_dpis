package com.ssmth.dpis.common.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "dpis_adm_users_mst")
public class UsersMstEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_mst_seq")
	@SequenceGenerator(name = "users_mst_seq", sequenceName = "users_mst_seq", allocationSize = 1)
	private Long slno;

	@Column(name = "user_id", length = 6, nullable = false, unique = true)
	private String userId;

	@Column(name = "user_name", length = 15, nullable = false, unique = true)
	private String userName;

	@Column(name = "encrypt_pwd", length = 250, nullable = false)
	private String encryptPwd;
	
	@Column(name = "raw_pwd", length = 10, nullable = false)
	private String rawPwd;

	@Column(name = "role_id", nullable = false)
	private Integer roleId;

	@Column(name = "display_user_name", length = 100, nullable = false)
	private String displayUserName;

	@Column(name = "mobile_no", length = 10)
	private Long mobileNo;

	@Column(name = "is_active")
	private Boolean isActive = false;

	@Column(name = "is_user_logged")
	private Boolean isUserLogged = false;

	@Column(name = "last_login_time")
	private LocalDateTime lastLoginTime;

	@Column(name = "login_user_ip_address", length = 100)
	private String loginUserIpAddress;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "role_id", insertable = false, updatable = false)
	private RolesMstEntity role;

	@Column(name = "last_pwd_modify_date")
	private LocalDateTime lastPwdModifyDate;

	public Long getSlno() {
		return slno;
	}

	public void setSlno(Long slno) {
		this.slno = slno;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEncryptPwd() {
		return encryptPwd;
	}

	public void setEncryptPwd(String encryptPwd) {
		this.encryptPwd = encryptPwd;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public String getDisplayUserName() {
		return displayUserName;
	}

	public void setDisplayUserName(String displayUserName) {
		this.displayUserName = displayUserName;
	}

	public Long getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(Long mobileNo) {
		this.mobileNo = mobileNo;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Boolean getIsUserLogged() {
		return isUserLogged;
	}

	public void setIsUserLogged(Boolean isUserLogged) {
		this.isUserLogged = isUserLogged;
	}

	public LocalDateTime getLastLoginTime() {
		return lastLoginTime;
	}

	public void setLastLoginTime(LocalDateTime lastLoginTime) {
		this.lastLoginTime = lastLoginTime;
	}

	public String getLoginUserIpAddress() {
		return loginUserIpAddress;
	}

	public void setLoginUserIpAddress(String loginUserIpAddress) {
		this.loginUserIpAddress = loginUserIpAddress;
	}

	public RolesMstEntity getRole() {
		return role;
	}

	public void setRole(RolesMstEntity role) {
		this.role = role;
	}

	public LocalDateTime getLastPwdModifyDate() {
		return lastPwdModifyDate;
	}

	public void setLastPwdModifyDate(LocalDateTime lastPwdModifyDate) {
		this.lastPwdModifyDate = lastPwdModifyDate;
	}

	public String getRawPwd() {
		return rawPwd;
	}

	public void setRawPwd(String rawPwd) {
		this.rawPwd = rawPwd;
	}
	
	

}
