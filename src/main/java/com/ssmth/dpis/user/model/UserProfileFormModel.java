package com.ssmth.dpis.user.model;

import java.time.LocalDateTime;

import com.ssmth.dpis.common.annotation.ValidAadharNoAnnotation;
import com.ssmth.dpis.common.annotation.ValidCharUppercaseLettersAndSpacesAnnotation;
import com.ssmth.dpis.common.annotation.ValidDateOfBirthAnnotation;
import com.ssmth.dpis.common.annotation.ValidEmailAnnotation;
import com.ssmth.dpis.common.annotation.ValidIndianMobileNoAnnotation;
import com.ssmth.dpis.common.annotation.ValidIndianPincodeAnnotation;
import com.ssmth.dpis.common.annotation.ValidPanCardNoAnnotation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserProfileFormModel {

	// Read-only account fields from UsersMstEntity
	private String userId;
	private String userName;
	private String roleName;
	private Boolean isActive;
	private LocalDateTime lastLoginTime;
	private LocalDateTime lastPwdModifyDate;

	// Editable fields synced with UsersMstEntity
	@NotBlank(message = "Display name is required.")
	@ValidCharUppercaseLettersAndSpacesAnnotation(min = 5, max = 25, message = "Display name must contain only uppercase letters (A-Z) and spaces with length between 5 and 25.")
	private String displayUserName;

	@ValidIndianMobileNoAnnotation(message = "Please enter a valid 10-digit Indian primary mobile number.")
	private String mobileNo;

	@ValidIndianMobileNoAnnotation(message = "Please enter a valid 10-digit Indian secondary mobile number.")
	private String secondaryMobileNo;

	// Extended profile fields from UserProfileEntity
	@ValidEmailAnnotation(message = "Please enter a valid email address.")
	@Size(max = 150, message = "Email must not exceed 150 characters.")
	private String email;

	@ValidDateOfBirthAnnotation(message = "Invalid Date of Birth. Use DD-MM-YYYY format (between 01-01-1947 and today).")
	private String dateOfBirth;

	@Pattern(regexp = "^$|^(Male|Female|Other)$", message = "Please select a valid gender.")
	private String gender;

	@Pattern(regexp = "^$|^(Married|Not Married)$", message = "Please select a valid marital status.")
	private String maritalStatus;

	@Size(max = 50, message = "Highest education qualification must not exceed 50 characters.")
	private String highestEducationQualification;

	@Size(max = 500, message = "Address must not exceed 500 characters.")
	private String address;

	@Size(max = 100, message = "Mandal must not exceed 100 characters.")
	private String mandal;

	@Size(max = 100, message = "City must not exceed 100 characters.")
	private String city;

	@Size(max = 100, message = "State must not exceed 100 characters.")
	private String state;

	@ValidIndianPincodeAnnotation(message = "Please enter a valid 6-digit Indian PIN code.")
	private String pincode;

	private Boolean sameAsPresentAddress = false;

	@Size(max = 500, message = "Permanent address must not exceed 500 characters.")
	private String permanentAddress;

	@Size(max = 100, message = "Permanent mandal must not exceed 100 characters.")
	private String permanentMandal;

	@Size(max = 100, message = "Permanent city must not exceed 100 characters.")
	private String permanentCity;

	@Size(max = 100, message = "Permanent state must not exceed 100 characters.")
	private String permanentState;

	@ValidIndianPincodeAnnotation(message = "Please enter a valid 6-digit Indian PIN code for permanent address.")
	private String permanentPincode;

	@ValidAadharNoAnnotation(message = "Please enter a valid 12-digit Aadhaar number.")
	private String aadharNo;

	@ValidPanCardNoAnnotation(message = "Please enter a valid 10-character PAN card number (e.g., ABCDE1234F).")
	private String panNo;

	// Display helpers for profile photo
	private String profilePhotoPreviewUrl;
	private String existingPhotoPath;

	// Audit metadata (read-only)
	private LocalDateTime updatedDate;
	private String updatedBy;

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

	public String getRoleName() {
		return roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public LocalDateTime getLastLoginTime() {
		return lastLoginTime;
	}

	public void setLastLoginTime(LocalDateTime lastLoginTime) {
		this.lastLoginTime = lastLoginTime;
	}

	public LocalDateTime getLastPwdModifyDate() {
		return lastPwdModifyDate;
	}

	public void setLastPwdModifyDate(LocalDateTime lastPwdModifyDate) {
		this.lastPwdModifyDate = lastPwdModifyDate;
	}

	public String getDisplayUserName() {
		return displayUserName;
	}

	public void setDisplayUserName(String displayUserName) {
		this.displayUserName = displayUserName;
	}

	public String getMobileNo() {
		return mobileNo;
	}

	public void setMobileNo(String mobileNo) {
		this.mobileNo = mobileNo;
	}

	public String getSecondaryMobileNo() {
		return secondaryMobileNo;
	}

	public void setSecondaryMobileNo(String secondaryMobileNo) {
		this.secondaryMobileNo = secondaryMobileNo;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(String dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getMaritalStatus() {
		return maritalStatus;
	}

	public void setMaritalStatus(String maritalStatus) {
		this.maritalStatus = maritalStatus;
	}

	public String getHighestEducationQualification() {
		return highestEducationQualification;
	}

	public void setHighestEducationQualification(String highestEducationQualification) {
		this.highestEducationQualification = highestEducationQualification;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getMandal() {
		return mandal;
	}

	public void setMandal(String mandal) {
		this.mandal = mandal;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public Boolean getSameAsPresentAddress() {
		return sameAsPresentAddress;
	}

	public void setSameAsPresentAddress(Boolean sameAsPresentAddress) {
		this.sameAsPresentAddress = sameAsPresentAddress;
	}

	public String getPermanentAddress() {
		return permanentAddress;
	}

	public void setPermanentAddress(String permanentAddress) {
		this.permanentAddress = permanentAddress;
	}

	public String getPermanentMandal() {
		return permanentMandal;
	}

	public void setPermanentMandal(String permanentMandal) {
		this.permanentMandal = permanentMandal;
	}

	public String getPermanentCity() {
		return permanentCity;
	}

	public void setPermanentCity(String permanentCity) {
		this.permanentCity = permanentCity;
	}

	public String getPermanentState() {
		return permanentState;
	}

	public void setPermanentState(String permanentState) {
		this.permanentState = permanentState;
	}

	public String getPermanentPincode() {
		return permanentPincode;
	}

	public void setPermanentPincode(String permanentPincode) {
		this.permanentPincode = permanentPincode;
	}

	public String getAadharNo() {
		return aadharNo;
	}

	public void setAadharNo(String aadharNo) {
		this.aadharNo = aadharNo;
	}

	public String getPanNo() {
		return panNo;
	}

	public void setPanNo(String panNo) {
		this.panNo = panNo;
	}

	public String getProfilePhotoPreviewUrl() {
		return profilePhotoPreviewUrl;
	}

	public void setProfilePhotoPreviewUrl(String profilePhotoPreviewUrl) {
		this.profilePhotoPreviewUrl = profilePhotoPreviewUrl;
	}

	public String getExistingPhotoPath() {
		return existingPhotoPath;
	}

	public void setExistingPhotoPath(String existingPhotoPath) {
		this.existingPhotoPath = existingPhotoPath;
	}

	public LocalDateTime getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(LocalDateTime updatedDate) {
		this.updatedDate = updatedDate;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

}
