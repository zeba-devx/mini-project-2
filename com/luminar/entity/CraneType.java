/**
 * @author: Zeba T A
 * @purpose: Entity class for CraneType
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "crane_types")
public class CraneType {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "type_id")
	private Long typeId;

	@NotBlank(message = "Crane Type Name is Required")
	@Size(min = 3, message = "Crane Type Name must atleat have 3 characters")
	@Column(name = "type_name", unique = true, nullable = false)
	private String typeName;

	@OneToMany(mappedBy = "craneType")
	private List<Crane> cranes = new ArrayList<>();

	public CraneType() {

	}

	public Long getTypeId() {
		return typeId;
	}

	public void setTypeId(Long typeId) {
		this.typeId = typeId;
	}

	public String getTypeName() {
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	public List<Crane> getCranes() {
		return cranes;
	}

	public void setCranes(List<Crane> cranes) {
		this.cranes = cranes;
	}

}
