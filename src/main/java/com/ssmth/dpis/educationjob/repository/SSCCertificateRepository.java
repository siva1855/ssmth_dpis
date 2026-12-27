package com.ssmth.dpis.educationjob.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCCertificateEntity;

@Repository
public interface SSCCertificateRepository extends JpaRepository<SSCCertificateEntity, Long> {

	List<SSCCertificateEntity> findAllByActiveFlgTrueOrderByIdDesc();

	List<SSCCertificateEntity> findByAddedByAndActiveFlgTrueOrderByIdDesc(String addedBy);

	Optional<SSCCertificateEntity> findByIdAndActiveFlgTrue(Long id);

	boolean existsByAddedByAndCertificateTypeNameIgnoreCaseAndActiveFlgTrue(String addedBy,
			String certificateTypeName);

	boolean existsByAddedByAndCertificateTypeNameIgnoreCaseAndActiveFlgTrueAndIdNot(String addedBy,
			String certificateTypeName, Long id);

	boolean existsByCertificateTypeNameIgnoreCaseAndActiveFlgTrue(String certificateTypeName);

	boolean existsByCertificateTypeNameIgnoreCaseAndActiveFlgTrueAndIdNot(String certificateTypeName, Long id);

}
