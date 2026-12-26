package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCCertificateEntity;

@Repository
public interface SSCCertificateRepository extends JpaRepository<SSCCertificateEntity, Long> {

	List<SSCCertificateEntity> findAllByOrderByIdDesc();

	List<SSCCertificateEntity> findByUserIdOrderByIdDesc(String userId);

}
