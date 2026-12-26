package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCAcademicDetailsEntity;

@Repository
public interface SSCAcademicDetailsRepository extends JpaRepository<SSCAcademicDetailsEntity, Long> {

	List<SSCAcademicDetailsEntity> findAllByOrderByIdDesc();

	List<SSCAcademicDetailsEntity> findByUserIdOrderByIdDesc(String userId);

}
