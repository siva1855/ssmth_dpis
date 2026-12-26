package com.ssmth.dpis.user.service;

import java.security.MessageDigest;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ssmth.dpis.common.entity.UsersMstEntity;
import com.ssmth.dpis.common.repository.UsersMstRepository;

@Service
public class ChangePwdService {

	@Autowired
	private UsersMstRepository userRepo;

	public boolean checkCurrentPassword(String userId, String currentPwd) {
		UsersMstEntity user = userRepo.findByUserNameAndIsActive(userId, true);
		return user != null && md5(currentPwd).equals(user.getEncryptPwd());
	}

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

		if (md5(newPwd).equals(user.getEncryptPwd())) {
			throw new RuntimeException("New password cannot be same as old");
		}

		user.setEncryptPwd(md5(newPwd));
		user.setLastPwdModifyDate(LocalDateTime.now());
		user.setRawPwd(newPwd);
		userRepo.save(user);
	}

	private boolean isValidPassword(String pwd) {
		return pwd.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@!#$%^&*_-]).{4,10}$");
	}

	private String md5(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			byte[] digest = md.digest(input.getBytes());
			StringBuilder sb = new StringBuilder();
			for (byte b : digest) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
}
