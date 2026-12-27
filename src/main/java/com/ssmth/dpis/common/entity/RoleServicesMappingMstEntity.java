package com.ssmth.dpis.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "dpis_adm_role_services_mapping_mst")
@Data
public class RoleServicesMappingMstEntity {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "slno")
    private Long slno;
	
	@Column(name = "role_id", nullable = false)
    private Integer roleId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isActive = false;
    
    @Column(name = "display_seq")
    private Integer displaySeq;
    
    @ManyToOne
    @JoinColumn(name = "service_id", insertable = false, updatable = false)
    private ServicesMstEntity servicesMstEntity;

}
