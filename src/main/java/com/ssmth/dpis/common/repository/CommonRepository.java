package com.ssmth.dpis.common.repository;

import java.io.Serializable;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ssmth.dpis.common.entity.CommonEntity;

import jakarta.persistence.Tuple;

@Repository
public interface CommonRepository extends JpaRepository<CommonEntity, Serializable>{
	
	@Query(value="SELECT s.service_id,s.parent_id,s.service_uri as target, s.service_name,r.role_id,s.is_parent "
			+ " from dpis_adm_services_mst s "
			+ " inner join dpis_adm_role_services_mapping_mst r on(s.service_id=r.service_id) "
			+ " where r.role_id=:role_id and r.is_active=true and s.is_active=true "
	        + " order by s.parent_id,r.display_seq ",nativeQuery = true)
	 List<Tuple> getUserServicesMenuList( @Param("role_id") Integer role_id);

}
