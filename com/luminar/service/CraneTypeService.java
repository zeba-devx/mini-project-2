/**
 * @author: Zeba T A
 * @purpose: Service Interface For CraneType
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.List;
import java.util.Map;

import com.luminar.entity.CraneType;

public interface CraneTypeService {
	
	public List<CraneType> getAllCraneType();
	
	public void saveCraneTypeDetails(CraneType craneType);
	
	public CraneType getCraneTypeById(Long craneTypeId);
	
	public void updateCraneTypeDetails(CraneType craneType);
	
	public Map<Long, Long> getCraneCountByType();

}
