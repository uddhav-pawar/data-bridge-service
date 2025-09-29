package com.tcs.data.bridge.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tcs.data.bridge.entities.EntityMaster;

@Repository
public interface EntityMasterRepository extends JpaRepository<EntityMaster, Long> {
	
	EntityMaster findByEntityName(String entityName);

}
