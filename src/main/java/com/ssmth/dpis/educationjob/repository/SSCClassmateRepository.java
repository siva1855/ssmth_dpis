package com.ssmth.dpis.educationjob.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCClassmateEntity;

@Repository
public interface SSCClassmateRepository extends JpaRepository<SSCClassmateEntity, Long> {

	List<SSCClassmateEntity> findAllByActiveFlgTrueOrderByIdDesc();

	List<SSCClassmateEntity> findByAddedByAndActiveFlgTrueOrderByIdDesc(String addedBy);

	Optional<SSCClassmateEntity> findByIdAndActiveFlgTrue(Long id);

	boolean existsByAddedByAndNameIgnoreCaseAndMobileAndActiveFlgTrue(String addedBy, String name, String mobile);

	boolean existsByAddedByAndNameIgnoreCaseAndMobileAndActiveFlgTrueAndIdNot(String addedBy, String name,
			String mobile, Long id);

	boolean existsByNameIgnoreCaseAndMobileAndActiveFlgTrue(String name, String mobile);

	boolean existsByNameIgnoreCaseAndMobileAndActiveFlgTrueAndIdNot(String name, String mobile, Long id);

}
