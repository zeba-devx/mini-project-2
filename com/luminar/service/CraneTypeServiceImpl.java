/**
 * @author: Zeba T A
 * @purpose: Service implementation class for CraneType
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.luminar.entity.CraneType;
import com.luminar.exception.CraneTypeNotFoundException;
import com.luminar.exception.DuplicateCraneTypeException;
import com.luminar.repository.CraneRepository;
import com.luminar.repository.CraneTypeRepository;

@Service
public class CraneTypeServiceImpl implements CraneTypeService {

	private final CraneTypeRepository craneTypeRepository;
	private final CraneRepository craneRepository;

	// Constructor injection for the required repository

	public CraneTypeServiceImpl(CraneTypeRepository craneTypeRepository, CraneRepository craneRepository) {
		this.craneTypeRepository = craneTypeRepository;
		this.craneRepository = craneRepository;
	}
	//======================================================================================================================================================
	
	/**
	 * Retrieves all crane types available in the system.
	 *
	 * @return list of all crane types
	 */
	@Override
	public List<CraneType> getAllCraneType() {
		return craneTypeRepository.findAll();
	}

	//======================================================================================================================================================

	/**
	 * Saves a new crane type after checking whether a crane type with the same name
	 * already exists. The duplicate check is case-insensitive.
	 *
	 * @param craneType the crane type details to be saved
	 * @throws DuplicateCraneTypeException if a crane type with the same name
	 *                                     already exists
	 */
	@Override
	public void saveCraneTypeDetails(CraneType craneType) {

		if (craneTypeRepository.existsByTypeNameIgnoreCase(craneType.getTypeName())) {

			throw new DuplicateCraneTypeException("Crane type already exists");
		}
		craneTypeRepository.save(craneType);

	}
	//======================================================================================================================================================

	/**
	 * Retrieves a crane type using its ID.
	 *
	 * @param craneTypeId the ID of the crane type
	 * @return the crane type associated with the given ID
	 * @throws CraneTypeNotFoundException if no crane type exists with the specified
	 *                                    ID
	 */
	@Override
	public CraneType getCraneTypeById(Long craneTypeId) {
		return craneTypeRepository.findById(craneTypeId)
				.orElseThrow(() -> new CraneTypeNotFoundException("Crane Type Not Found"));
	}

	//======================================================================================================================================================

	/**
	 * Updates the name of an existing crane type after checking for duplicate
	 * names. The duplicate check is case-insensitive and excludes the current crane
	 * type.
	 *
	 * @param craneType the updated crane type details
	 * @throws CraneTypeNotFoundException  if the crane type does not exist
	 * @throws DuplicateCraneTypeException if another crane type already has the
	 *                                     same name
	 */

	@Override
	public void updateCraneTypeDetails(CraneType craneType) {
		CraneType existingCraneType = craneTypeRepository.findById(craneType.getTypeId())
				.orElseThrow(() -> new CraneTypeNotFoundException("Crane Type Not Found"));

		if (craneTypeRepository.existsByTypeNameIgnoreCaseAndTypeIdNot(craneType.getTypeName(),
				craneType.getTypeId())) {
			throw new DuplicateCraneTypeException("Crane type already exists");
		}
		existingCraneType.setTypeName(craneType.getTypeName());

		craneTypeRepository.save(existingCraneType);

	}

	//======================================================================================================================================================

	/**
	 * Retrieves the number of cranes registered under each crane type. Uses a
	 * custom repository query to group cranes by their type and stores the results
	 * in a Map.
	 *
	 * @return a map containing crane type IDs as keys and their respective crane
	 *         counts as values
	 */
	@Override
	public Map<Long, Long> getCraneCountByType() {
		List<Object[]> results = craneRepository.countCranesByType();

		Map<Long, Long> craneCounts = new HashMap<>();

		for (Object[] row : results) {
			Long typeId = (Long) row[0];
			Long count = (Long) row[1];

			craneCounts.put(typeId, count);
		}

		return craneCounts;
	}

}
