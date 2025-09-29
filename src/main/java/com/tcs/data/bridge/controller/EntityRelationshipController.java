package com.tcs.data.bridge.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tcs.data.bridge.entities.EntityRelationship;
import com.tcs.data.bridge.repo.EntityRelationshipRepository;

@RestController
@RequestMapping("/relationships")
public class EntityRelationshipController {

	private final EntityRelationshipRepository relationshipRepository;

	public EntityRelationshipController(EntityRelationshipRepository relationshipRepository) {
		this.relationshipRepository = relationshipRepository;
	}

	@PostMapping
	public ResponseEntity<EntityRelationship> create(@RequestBody EntityRelationship rel) {
		return ResponseEntity.ok(relationshipRepository.save(rel));
	}

	@GetMapping
	public ResponseEntity<List<EntityRelationship>> listAll() {
		return ResponseEntity.ok(relationshipRepository.findAll());
	}

	@GetMapping("/{id}")
	public ResponseEntity<EntityRelationship> getById(@PathVariable Long id) {
		return relationshipRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/from/{entityId}")
	public ResponseEntity<List<EntityRelationship>> getByFromEntity(@PathVariable Long entityId) {
		return ResponseEntity.ok(relationshipRepository.findByFromEntityId(entityId));
	}

	@PutMapping("/{id}")
	public ResponseEntity<EntityRelationship> update(@PathVariable Long id, @RequestBody EntityRelationship updated) {
		return relationshipRepository.findById(id).map(existing -> {
			existing.setFromEntityId(updated.getFromEntityId());
			existing.setToEntityId(updated.getToEntityId());
			existing.setJoinType(updated.getJoinType());
			existing.setJoinCondition(updated.getJoinCondition());
			return ResponseEntity.ok(relationshipRepository.save(existing));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		relationshipRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
