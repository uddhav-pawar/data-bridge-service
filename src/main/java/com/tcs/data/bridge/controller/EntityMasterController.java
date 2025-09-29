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

import com.tcs.data.bridge.entities.EntityMaster;
import com.tcs.data.bridge.repo.EntityMasterRepository;

@RestController
@RequestMapping("/entity-master")
public class EntityMasterController {

    private final EntityMasterRepository entityMasterRepository;

    public EntityMasterController(EntityMasterRepository entityMasterRepository) {
        this.entityMasterRepository = entityMasterRepository;
    }

    @PostMapping
    public ResponseEntity<EntityMaster> create(@RequestBody EntityMaster entity) {
        return ResponseEntity.ok(entityMasterRepository.save(entity));
    }

    @GetMapping
    public ResponseEntity<List<EntityMaster>> listAll() {
        return ResponseEntity.ok(entityMasterRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityMaster> getById(@PathVariable Long id) {
        return entityMasterRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntityMaster> update(@PathVariable Long id, @RequestBody EntityMaster updated) {
        return entityMasterRepository.findById(id).map(existing -> {
            existing.setEntityName(updated.getEntityName());
            existing.setTableName(updated.getTableName());
            existing.setSchemaName(updated.getSchemaName());
            existing.setDbConfigId(updated.getDbConfigId());
            return ResponseEntity.ok(entityMasterRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        entityMasterRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
