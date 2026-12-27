package com.ssmth.dpis.common.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "dpis_adm_change_userpwd_log")
public class UserChangePwdLogEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "change_userpwd_log_seq")
	@SequenceGenerator(name = "change_userpwd_log_seq", sequenceName = "change_userpwd_log_seq", allocationSize = 1)
	@Column(name = "log_id")
	private Long logId;

	@Column(name = "user_id", length = 6, nullable = false)
	private String userId;

	@Column(name = "user_name", length = 15, nullable = false)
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
	private Boolean isActive;

	@Column(name = "is_user_logged")
	private Boolean isUserLogged;

	@Column(name = "last_login_time")
	private LocalDateTime lastLoginTime;

	@Column(name = "login_user_ip_address", length = 100)
	private String loginUserIpAddress;

	@Column(name = "last_pwd_modify_date")
	private LocalDateTime lastPwdModifyDate;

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

	public String getRawPwd() {
		return rawPwd;
	}

	public void setRawPwd(String rawPwd) {
		this.rawPwd = rawPwd;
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

	public LocalDateTime getLastPwdModifyDate() {
		return lastPwdModifyDate;
	}

	public void setLastPwdModifyDate(LocalDateTime lastPwdModifyDate) {
		this.lastPwdModifyDate = lastPwdModifyDate;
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
