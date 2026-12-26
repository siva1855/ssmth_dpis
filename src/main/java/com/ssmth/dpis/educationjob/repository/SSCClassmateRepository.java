package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCClassmateEntity;

@Repository
public interface SSCClassmateRepository extends JpaRepository<SSCClassmateEntity, Long> {

	List<SSCClassmateEntity> findAllByOrderByIdDesc();

	List<SSCClassmateEntity> findByUserIdOrderByIdDesc(String userId);

}
