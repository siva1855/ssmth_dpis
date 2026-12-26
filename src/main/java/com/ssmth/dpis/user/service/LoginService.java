package com.ssmth.dpis.user.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ssmth.dpis.common.util.CommonUtils;

import jakarta.persistence.Tuple;
import com.ssmth.dpis.common.repository.CommonRepository;

@Service
public class LoginService {
	
	@Autowired
	CommonRepository CommonRepository;

	public List<?> getUserServicesMenuList(Integer role_code) {
		List<Tuple> report = CommonRepository.getUserServicesMenuList(role_code);
		return CommonUtils.convertTuplesToListMap(report);
	}

}
