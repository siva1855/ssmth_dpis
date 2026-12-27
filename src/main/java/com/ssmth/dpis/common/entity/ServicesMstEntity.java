package com.ssmth.dpis.common.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "dpis_adm_services_mst")
@Data
public class ServicesMstEntity {

	@Id
	@Column(name = "service_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long serviceId;

	@Column(name = "service_name", length = 150)
	private String serviceName;

	@Column(name = "service_desc")
	private String serviceDesc;

	@Column(name = "service_uri")
	private String serviceURI;

	@Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
	private Boolean isActive = false;

	@Column(name = "parent_id", columnDefinition = "INT DEFAULT 0", nullable = false)
	private Integer parentId = 0;

	//@Column(name = "display_order")
	//private Integer displayOrder;

	@Column(name = "service_location")
	private String serviceLocation;
	
	@Column(name = "is_parent")
	private boolean isParent;
	
	@Column(name = "created_date")
	private LocalDateTime createdDate;
	
	@Column(name = "created_user_ip_address", length = 100)
	private String createdUserIPAddress;
}
