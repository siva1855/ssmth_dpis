package com.ssmth.dpis.educationjob.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.educationjob.entity.CertificateTypeMstEntity;

@Repository
public interface CertificateTypeMstRepository extends JpaRepository<CertificateTypeMstEntity, Integer>{
	
	List<CertificateTypeMstEntity> findAllByActiveFlgTrueAndCertificateType(String certType);

}
