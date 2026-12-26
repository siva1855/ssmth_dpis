package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCPhotoEntity;

@Repository
public interface SSCPhotoRepository extends JpaRepository<SSCPhotoEntity, Long> {

	List<SSCPhotoEntity> findAllByOrderByIdDesc();

	List<SSCPhotoEntity> findByUserIdOrderByIdDesc(String userId);

}
