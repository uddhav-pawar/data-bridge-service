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

import com.tcs.data.bridge.entities.BusinessAttribute;
import com.tcs.data.bridge.repo.BusinessAttributeRepository;

@RestController
@RequestMapping("/attributes")
public class BusinessAttributeController {

    private final BusinessAttributeRepository attributeRepository;

    public BusinessAttributeController(BusinessAttributeRepository attributeRepository) {
        this.attributeRepository = attributeRepository;
    }

    @PostMapping
    public ResponseEntity<BusinessAttribute> create(@RequestBody BusinessAttribute attr) {
        return ResponseEntity.ok(attributeRepository.save(attr));
    }

    @GetMapping
    public ResponseEntity<List<BusinessAttribute>> listAll() {
        return ResponseEntity.ok(attributeRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusinessAttribute> getById(@PathVariable Long id) {
        return attributeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/entity/{entityId}")
    public ResponseEntity<List<BusinessAttribute>> getByEntity(@PathVariable Long entityId) {
        return ResponseEntity.ok(attributeRepository.findByEntityId(entityId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BusinessAttribute> update(@PathVariable Long id, @RequestBody BusinessAttribute updated) {
        return attributeRepository.findById(id).map(existing -> {
            existing.setDisplayName(updated.getDisplayName());
            existing.setColumnName(updated.getColumnName());
            existing.setDataType(updated.getDataType());
            existing.setEntityId(updated.getEntityId());
            return ResponseEntity.ok(attributeRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        attributeRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
