package com.ssmth.dpis.springsecurity.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.stereotype.Component;

import com.ssmth.dpis.common.entity.UserLoginTrackEntity;
import com.ssmth.dpis.common.repository.UserLoginTrackRepository;

@Component
public class UserLoginFailureListener implements ApplicationListener<AuthenticationFailureBadCredentialsEvent> {
	
	private static final Logger logger = LoggerFactory.getLogger(UserLoginFailureListener.class);
	
	@Autowired
	private UserLoginTrackRepository userLoginTrackRepo;

	@Override
	public void onApplicationEvent(AuthenticationFailureBadCredentialsEvent event) {
		logger.info("========UserLoginFailureListener class Started{}");
		Authentication auth=event.getAuthentication();
        WebAuthenticationDetails authDetails = (WebAuthenticationDetails) auth.getDetails();
        UserLoginTrackEntity failedLogin=new UserLoginTrackEntity();
        failedLogin.setFromIp(authDetails.getRemoteAddress());
        failedLogin.setLoginStatus("User Login Failed");
        failedLogin.setLoginDate(Instant.now());
        failedLogin.setUserName(auth.getPrincipal()+"");
        failedLogin=userLoginTrackRepo.save(failedLogin);
        logger.info("UserLoginFailureListener class login for User Name {} from IP Address {}",auth.getPrincipal(),authDetails.getRemoteAddress());
		
		
	}

}
