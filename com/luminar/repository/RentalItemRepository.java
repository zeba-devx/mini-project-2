/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for RentalItem 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.luminar.entity.RentalItem;

public interface RentalItemRepository extends JpaRepository<RentalItem, Long> {

	@Query("""
			    SELECT CASE WHEN COUNT(ri) > 0 THEN true ELSE false END
			    FROM RentalItem ri
			    JOIN ri.rental r
			    WHERE ri.crane.craneId = :craneId
			    AND r.rentalStatus IN :statuses
			    AND r.startDate <= :newEndDate
			    AND r.endDate >= :newStartDate
			""")
	boolean existsOverlappingBooking(@Param("craneId") Long craneId, @Param("newStartDate") LocalDate newStartDate,
			@Param("newEndDate") LocalDate newEndDate, @Param("statuses") List<String> statuses);

	@Query("""
			    SELECT CASE WHEN COUNT(ri) > 0 THEN true ELSE false END
			    FROM RentalItem ri
			    JOIN ri.rental r
			    WHERE ri.crane.craneId = :craneId
			    AND r.rentalId <> :rentalId
			    AND r.rentalStatus IN :statuses
			    AND r.startDate <= :newEndDate
			    AND r.endDate >= :newStartDate
			""")
	boolean existsOverlappingBooking(Long craneId, Long rentalId, LocalDate newStartDate, LocalDate newEndDate,
			List<String> statuses);
	
	@Query("""
		    SELECT DISTINCT ri
		    FROM RentalItem ri
		    JOIN FETCH ri.crane c
		    JOIN FETCH c.craneType
		    JOIN FETCH ri.rental r
		""")
		List<RentalItem> findAllForCraneReport();
	
	

}
