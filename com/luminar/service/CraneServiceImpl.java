/**
 * @author: Zeba T A
 * @purpose: Service implementation class for crane
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.luminar.dto.CraneOptionDTO;
import com.luminar.entity.Crane;
import com.luminar.entity.CraneType;
import com.luminar.exception.CraneException;
import com.luminar.exception.CraneNotFoundException;
import com.luminar.repository.CraneRepository;
import com.luminar.repository.CraneTypeRepository;

@Service
public class CraneServiceImpl implements CraneService {

	private final CraneRepository craneRepository;
	private final CraneTypeRepository craneTypeRepository;

	// Constructor injection for the required repository
	
	public CraneServiceImpl(CraneRepository craneRepository, CraneTypeRepository craneTypeRepository) {
		this.craneRepository = craneRepository;
		this.craneTypeRepository = craneTypeRepository;
	}
	
	//==================================================================================================================================
	
	/**
	 * Retrieves the total number of cranes registered in the system.
	 *
	 * @return total count of cranes
	 */
	
	@Override
	public long getTotalCranes() {
		return craneRepository.count();
	}
	
	//==================================================================================================================================
	
	/**
	 * Retrieves all cranes belonging to the specified crane type.
	 *
	 * @param id the ID of the crane type
	 * @return list of cranes associated with the given crane type
	 */

	@Override
	public List<Crane> getCraneOfTypeId(Long id) {
		return craneRepository.findByCraneType_TypeId(id);
	}
	
	//==================================================================================================================================
	
	/**
	 * Retrieves all crane records from the database.
	 *
	 * @return list of all cranes
	 */

	@Override
	public List<Crane> getAllCranes() {
		return craneRepository.findAll();

	}
	
	//==================================================================================================================================
	
	/**
	 * Saves new crane details after validating the registration number
	 * and verifying the existence of the selected crane type.
	 *
	 * @param crane the crane details to be saved
	 * @throws CraneException if the registration number already exists
	 *                       or the specified crane type is invalid
	 */

	@Override
	public void saveCraneDetails(Crane crane) {
		if(craneRepository.existsByRegistrationNumber(crane.getRegistrationNumber())) {
			throw new CraneException("Registernumber already exists");
		}
		
		CraneType craneType = craneTypeRepository.findById(crane.getCraneType().getTypeId())
				.orElseThrow(() -> new CraneException("Invalid Type Id"));

		crane.setCraneType(craneType);
		craneRepository.save(crane);
	}

	//==================================================================================================================================

	/**
	 * Retrieves crane details using the crane ID.
	 *
	 * @param id the ID of the crane
	 * @return the crane associated with the given ID
	 * @throws CraneNotFoundException if no crane exists with the specified ID
	 */

	@Override
	public Crane getCraneById(Long id) {
		return craneRepository.findById(id)
				.orElseThrow(() -> new CraneNotFoundException("Crane Not Found With Given Id"));
	}
	
	//==================================================================================================================================

	/**
	 * Updates the details of an existing crane.
	 * Validates the crane type and checks for duplicate registration numbers,
	 * excluding the current crane from the duplicate check.
	 *
	 * @param crane the updated crane details
	 * @throws CraneException if the crane type is invalid
	 *                       or the registration number already exists
	 * @throws CraneNotFoundException if the crane does not exist
	 */

	@Override
	public void updateCraneDetails(Crane crane) {
		CraneType craneType = craneTypeRepository.findById(crane.getCraneType().getTypeId())
				.orElseThrow(() -> new CraneException("Invalid Type Id"));

		if(craneRepository.existsByRegistrationNumberAndCraneIdNot(crane.getRegistrationNumber(), crane.getCraneId())) {
			throw new CraneException("Registration Number already Exists");
		}
		Crane existingCrane = craneRepository.findById(crane.getCraneId())
				.orElseThrow(() -> new CraneNotFoundException("Crane Not Found With Given Id"));

		existingCrane.setCraneName(crane.getCraneName());
		existingCrane.setRegistrationNumber(crane.getRegistrationNumber());
		existingCrane.setCraneType(craneType);
		existingCrane.setCapacity(crane.getCapacity());
		existingCrane.setRatePerDay(crane.getRatePerDay());
		existingCrane.setCraneStatus(crane.getCraneStatus());

		craneRepository.save(existingCrane);

	}
	
	//==================================================================================================================================

	/**
	 * Deletes a crane from the system using its ID.
	 *
	 * @param id the ID of the crane to be deleted
	 * @throws CraneNotFoundException if no crane exists with the specified ID
	 */

	@Override
	public void deleteCraneDetails(Long id) {
		Crane crane = craneRepository.findById(id)
				.orElseThrow(() -> new CraneNotFoundException("Crane Not Found With Given Id"));

		craneRepository.delete(crane);

	}
	
	//==================================================================================================================================
	
	/**
	 * Retrieves available cranes belonging to the specified crane type
	 * and converts them into CraneOptionDTO objects for selection in rental forms.
	 *
	 * @param typeId the ID of the crane type
	 * @return list of available crane options containing essential crane details
	 */

	@Override
	public List<CraneOptionDTO> getAvailableCraneByType(Long typeId) {
		return craneRepository.findByCraneType_TypeIdAndCraneStatus(typeId, "Available").stream()
				.map(crane -> new CraneOptionDTO(crane.getCraneId(), crane.getCraneName(),
						crane.getRegistrationNumber(), crane.getCapacity(), crane.getRatePerDay()))
				.toList();
	}
	
	//==================================================================================================================================

	/**
	 * Retrieves crane details for the given list of crane IDs
	 * and converts them into CraneOptionDTO objects.
	 * Used to populate crane selections with their essential details.
	 *
	 * @param craneIds list of crane IDs
	 * @return list of crane options containing crane ID, name,
	 *         registration number, capacity, and daily rental rate
	 */

	
	@Override
	public List<CraneOptionDTO> getCraneOptionsByIds(List<Long> craneIds) {
		  return craneRepository.findAllById(craneIds)
		            .stream()
		            .map(crane -> new CraneOptionDTO(
		                    crane.getCraneId(),
		                    crane.getCraneName(),
		                    crane.getRegistrationNumber(),
		                    crane.getCapacity(),
		                    crane.getRatePerDay()
		            ))
		            .toList();
	}
	

}
