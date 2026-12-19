/**
 * @author: Zeba T A
 * @purpose: Service Interface For Crane
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.service;

import java.util.List;

import com.luminar.dto.CraneOptionDTO;
import com.luminar.entity.Crane;

public interface CraneService {

	public long getTotalCranes();

	public List<Crane> getCraneOfTypeId(Long id);

	public List<Crane> getAllCranes();

	public void saveCraneDetails(Crane crane);

	public Crane getCraneById(Long id);

	public void updateCraneDetails(Crane crane);

	public void deleteCraneDetails(Long id);
	
	public List<CraneOptionDTO> getAvailableCraneByType(Long typeId);
	
	public List<CraneOptionDTO> getCraneOptionsByIds(List<Long> craneIds);

}
