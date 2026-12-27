package com.ssmth.dpis.educationjob.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCAcademicDetailsEntity;

@Repository
public interface SSCAcademicDetailsRepository extends JpaRepository<SSCAcademicDetailsEntity, Long> {

	List<SSCAcademicDetailsEntity> findAllByActiveFlgTrueOrderByIdDesc();

	List<SSCAcademicDetailsEntity> findByAddedByAndActiveFlgTrueOrderByIdDesc(String addedBy);

	Optional<SSCAcademicDetailsEntity> findByIdAndActiveFlgTrue(Long id);

}
