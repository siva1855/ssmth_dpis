package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.SSCCertificateLogEntity;

@Repository
public interface SSCCertificateLogRepository extends JpaRepository<SSCCertificateLogEntity, Long> {

	List<SSCCertificateLogEntity> findByRefIdOrderByLogIdDesc(Long refId);

}
