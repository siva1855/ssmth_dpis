package com.ssmth.dpis.springsecurity.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ssmth.dpis.common.entity.UsersMstEntity;
import com.ssmth.dpis.common.repository.UsersMstRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService{

	private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);
	
	@Autowired
	private UsersMstRepository userRepo;
	
	@Override
	public UserDetails loadUserByUsername(String username)  {
		UsersMstEntity userMst = null;
		try {
			userMst = userRepo.findByUserNameAndIsActive(username,true);
		} catch (UsernameNotFoundException e) {
			e.printStackTrace();
		}
		logger.info("===CustomUserDetailsService class loadUserByUsername() User Credentials  are  {}",userMst);
		return new CustomUserDetails(userMst);
	}
 
}
