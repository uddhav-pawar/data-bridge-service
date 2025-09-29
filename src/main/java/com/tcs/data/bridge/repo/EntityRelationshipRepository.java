package com.tcs.data.bridge.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tcs.data.bridge.entities.EntityRelationship;

@Repository
public interface EntityRelationshipRepository extends JpaRepository<EntityRelationship, Long> {
	
	EntityRelationship findByFromEntityIdAndToEntityId(Long fromEntityId, Long toEntityId);

	List<EntityRelationship> findByFromEntityId(Long fromEntityId);

}
