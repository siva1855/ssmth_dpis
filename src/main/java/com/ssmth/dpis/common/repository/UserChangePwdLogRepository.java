package com.ssmth.dpis.common.repository;

import java.io.Serializable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.common.entity.UserChangePwdLogEntity;

@Repository
public interface UserChangePwdLogRepository extends JpaRepository<UserChangePwdLogEntity, Serializable> {

}
