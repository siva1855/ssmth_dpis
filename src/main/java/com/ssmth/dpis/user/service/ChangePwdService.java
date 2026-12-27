package com.ssmth.dpis.user.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssmth.dpis.common.entity.UserChangePwdLogEntity;
import com.ssmth.dpis.common.entity.UsersMstEntity;
import com.ssmth.dpis.common.repository.UserChangePwdLogRepository;
import com.ssmth.dpis.common.repository.UsersMstRepository;
import com.ssmth.dpis.common.util.CommonUtils;
import com.ssmth.dpis.common.util.EncryptAndDecryptUtils;

@Service
public class ChangePwdService {

	@Autowired
	private UsersMstRepository userRepo;

	@Autowired
	private UserChangePwdLogRepository changeUserPwdLogRepo;

	public boolean checkCurrentPassword(String userId, String currentPwd) {
		UsersMstEntity user = userRepo.findByUserNameAndIsActive(userId, true);
		return user != null && matchesPassword(currentPwd, user.getEncryptPwd());
	}

	@Transactional
	public void updatePassword(String userId, String newPwd, String confirmPwd) {

		if (!newPwd.equals(confirmPwd)) {
			throw new RuntimeException("Passwords do not match");
		}

		if (!isValidPassword(newPwd)) {
			throw new RuntimeException("Password must be 4–10 chars with Upper, Lower, Number & Special");
		}

		UsersMstEntity user = userRepo.findByUserNameAndIsActive(userId, true);
		if (user == null) {
			throw new RuntimeException("User not found");
		}

		if (matchesPassword(newPwd, user.getEncryptPwd())) {
			throw new RuntimeException("New password cannot be same as old");
		}

		UserChangePwdLogEntity logEntity = new UserChangePwdLogEntity();
		logEntity.setUserId(user.getUserId());
		logEntity.setUserName(user.getUserName());
		logEntity.setEncryptPwd(user.getEncryptPwd());
		logEntity.setRawPwd(user.getRawPwd());
		logEntity.setRoleId(user.getRoleId());
		logEntity.setDisplayUserName(user.getDisplayUserName());
		logEntity.setMobileNo(user.getMobileNo());
		logEntity.setIsActive(user.getIsActive());
		logEntity.setIsUserLogged(user.getIsUserLogged());
		logEntity.setLastLoginTime(user.getLastLoginTime());
		logEntity.setLoginUserIpAddress(user.getLoginUserIpAddress());
		logEntity.setLastPwdModifyDate(user.getLastPwdModifyDate());
		logEntity.setLogType("UPDATE");
		logEntity.setLogTimestamp(LocalDateTime.now());
		logEntity.setLoggedBy(userId);
		logEntity.setLogUserIpAdrs(CommonUtils.getClientIpAddress());
		changeUserPwdLogRepo.save(logEntity);

		user.setEncryptPwd(encryptPassword(newPwd));
		user.setLastPwdModifyDate(LocalDateTime.now());
		user.setRawPwd(newPwd);
		userRepo.save(user);
	}

	private boolean isValidPassword(String pwd) {
		return pwd.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@!#$%^&*_-]).{4,10}$");
	}

	private String encryptPassword(String input) {
		try {
			return EncryptAndDecryptUtils.encrypt(input);
		} catch (Exception e) {
			throw new IllegalStateException("Failed to encrypt password", e);
		}
	}

	private boolean matchesPassword(String rawPassword, String encryptedPassword) {
		if (rawPassword == null || encryptedPassword == null) {
			return false;
		}
		try {
			String decryptedPassword = EncryptAndDecryptUtils.decrypt(encryptedPassword);
			return MessageDigest.isEqual(
					rawPassword.getBytes(StandardCharsets.UTF_8),
					decryptedPassword.getBytes(StandardCharsets.UTF_8)
			);
		} catch (Exception e) {
			return false;
		}
	}
}
