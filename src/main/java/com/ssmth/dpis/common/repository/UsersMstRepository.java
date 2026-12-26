package com.ssmth.dpis.common.repository;

import java.io.Serializable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.common.entity.UsersMstEntity;

@Repository
public interface UsersMstRepository extends JpaRepository<UsersMstEntity, Serializable> {

	public UsersMstEntity findByUserNameAndIsActive(String userName, boolean isActive);

}
