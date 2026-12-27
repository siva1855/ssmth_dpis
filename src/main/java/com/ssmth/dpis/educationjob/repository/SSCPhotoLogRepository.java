package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCPhotoLogEntity;

@Repository
public interface SSCPhotoLogRepository extends JpaRepository<SSCPhotoLogEntity, Long> {

	List<SSCPhotoLogEntity> findByRefIdOrderByLogIdDesc(Long refId);

}
