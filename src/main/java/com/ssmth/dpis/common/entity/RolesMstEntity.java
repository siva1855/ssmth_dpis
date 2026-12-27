package com.ssmth.dpis.common.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "dpis_adm_roles_mst", uniqueConstraints = { @UniqueConstraint(columnNames = "role_name") })

public class RolesMstEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "role_id")
	private Integer roleId;

	@Column(name = "role_name", length = 50, nullable = false, unique = true)
	private String roleName;

	@Column(name = "role_desc", length = 250)
	private String roleDesc;

	@Column(name = "is_active")
	private Boolean isActive = false;

	/**
	 * Ensures role name is always stored in uppercase to match database CHECK
	 * constraint: role_name = upper(role_name)
	 */
	public void setRoleName(String roleName) {
		this.roleName = roleName != null ? roleName.toUpperCase() : null;
	}

	public Integer getRoleId() {
		return roleId;
	}

	public void setRoleId(Integer roleId) {
		this.roleId = roleId;
	}

	public String getRoleDesc() {
		return roleDesc;
	}

	public void setRoleDesc(String roleDesc) {
		this.roleDesc = roleDesc;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public String getRoleName() {
		return roleName;
	}
	
	
}
