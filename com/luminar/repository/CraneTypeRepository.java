/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for CraneType 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;



import org.springframework.data.jpa.repository.JpaRepository;


import com.luminar.entity.CraneType;

public interface CraneTypeRepository extends JpaRepository<CraneType, Long>{
	
	boolean existsByTypeNameIgnoreCase(String typeName);
	
	boolean existsByTypeNameIgnoreCaseAndTypeIdNot(String typeName,Long typeId);
	
	

}
