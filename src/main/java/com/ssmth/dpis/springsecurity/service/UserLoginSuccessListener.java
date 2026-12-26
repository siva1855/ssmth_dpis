package com.ssmth.dpis.springsecurity.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

import com.ssmth.dpis.common.entity.UserLoginTrackEntity;
import com.ssmth.dpis.common.repository.UserLoginTrackRepository;

@Component
public class UserLoginSuccessListener implements ApplicationListener<AuthenticationSuccessEvent> {

	private static final Logger logger = LoggerFactory.getLogger(UserLoginSuccessListener.class);

	@Autowired
	private UserLoginTrackRepository userLoginTrackRepo;

	@Override
	public void onApplicationEvent(AuthenticationSuccessEvent event) {
		logger.info("========UserLoginSuccessListener class Started{}");
		Authentication auth = event.getAuthentication();
		WebAuthenticationDetails authDetails = (WebAuthenticationDetails) auth.getDetails();
		UserLoginTrackEntity successLogin = new UserLoginTrackEntity();
		successLogin.setFromIp(authDetails.getRemoteAddress());
		successLogin.setLoginStatus("User Login Success");
		successLogin.setLoginDate(Instant.now());
		CustomUserDetails CurrentUser = (CustomUserDetails) auth.getPrincipal();
		successLogin.setUserName(CurrentUser.getUsername());
		successLogin = userLoginTrackRepo.save(successLogin);
		logger.info("UserLoginSuccessListener class for User Name {} from IP {}", CurrentUser.getUsername(),authDetails.getRemoteAddress());

	}

}
