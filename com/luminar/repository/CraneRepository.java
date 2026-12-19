/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for Crane 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.luminar.entity.Crane;


public interface CraneRepository extends JpaRepository<Crane, Long> {

	
	@Query("""
		    SELECT c.craneType.typeId, COUNT(c)
		    FROM Crane c
		    GROUP BY c.craneType.typeId
		    """)
		List<Object[]> countCranesByType();
		
		List<Crane > findByCraneType_TypeId(Long typeId);
		
		boolean existsByRegistrationNumber(String registrationNumber);

		boolean existsByRegistrationNumberAndCraneIdNot(
		    String registrationNumber, Long craneId);
		
		List<Crane> findByCraneType_TypeIdAndCraneStatus(Long typeId,String craneStatus);
		
		@Query("""
			    SELECT c
			    FROM Crane c
			    LEFT JOIN FETCH c.craneType
			    ORDER BY c.craneId
			""")
			List<Crane> findAllForCraneReport();
}
