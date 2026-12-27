package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCAcademicDetailsLogEntity;

@Repository
public interface SSCAcademicDetailsLogRepository extends JpaRepository<SSCAcademicDetailsLogEntity, Long> {

	List<SSCAcademicDetailsLogEntity> findByRefIdOrderByLogIdDesc(Long refId);

}
