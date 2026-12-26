package com.ssmth.dpis.springsecurity.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ssmth.dpis.common.entity.UsersMstEntity;

public class CustomUserDetails implements UserDetails {
	
	private static final long serialVersionUID = 1L;
	private static final Logger logger = LoggerFactory.getLogger(CustomUserDetails.class);
	
    @Autowired
	private UsersMstEntity userMst;
 
	public CustomUserDetails(UsersMstEntity userMst) {
		super();
 
		this.userMst = userMst;
		logger.info("====CustomUserDetails class User Initialized {}");
		
	}
 
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> grantedAuthorities = new ArrayList<>();		
			grantedAuthorities.add(new SimpleGrantedAuthority(userMst.getRole().getRoleName()));
		return grantedAuthorities;
	}
	@Override
	public String getPassword() {
		if(userMst!=null) {
			return userMst.getEncryptPwd();	
		}
		return "";
	}
 
	@Override
	public String getUsername() {
		return userMst.getUserName();
	}
 
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}
 
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}
 
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
 
	@Override
	public boolean isEnabled() {
		return true;
	}

	public UsersMstEntity getUserMst() {
		return userMst;
	}

	public void setUserMst(UsersMstEntity userMst) {
		this.userMst = userMst;
	}
 
	

}
