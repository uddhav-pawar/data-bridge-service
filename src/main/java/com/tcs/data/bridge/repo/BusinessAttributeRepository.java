package com.tcs.data.bridge.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tcs.data.bridge.entities.BusinessAttribute;

@Repository
public interface BusinessAttributeRepository extends JpaRepository<BusinessAttribute, Long> {

	BusinessAttribute findByDisplayNameAndEntityId(String displayName, Long entityId);

	List<BusinessAttribute> findByEntityId(Long entityId);

}
