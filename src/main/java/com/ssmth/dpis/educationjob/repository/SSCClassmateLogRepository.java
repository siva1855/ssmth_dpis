package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCClassmateLogEntity;

@Repository
public interface SSCClassmateLogRepository extends JpaRepository<SSCClassmateLogEntity, Long> {

	List<SSCClassmateLogEntity> findByRefIdOrderByLogIdDesc(Long refId);

}
