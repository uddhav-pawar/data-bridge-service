package com.tcs.data.bridge.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tcs.data.bridge.dto.BusinessAttributeDTO;
import com.tcs.data.bridge.entities.DbConnectionConfig;
import com.tcs.data.bridge.repo.DbConnectionConfigRepository;
import com.tcs.data.bridge.service.DatabaseConnectionService;
import com.tcs.data.bridge.service.DatabaseMetadataService;

@RestController
@RequestMapping("/db")
public class DatabaseController {

	@Autowired
	private DatabaseMetadataService metadataService;

	@Autowired
	private DatabaseConnectionService service;

	@Autowired
	private DbConnectionConfigRepository configRepository;

	@PostMapping("/config/test")
	public ResponseEntity<String> testConnection(@RequestBody DbConnectionConfig config) {
		boolean isValid = service.testConnection(config);
		return ResponseEntity.ok(isValid ? "Connection Successful" : "Connection Failed");
	}

	/**
	 * Create a new DB config (after testing connection)
	 */
	@PostMapping("/config/testAndAdd")
	public ResponseEntity<?> create(@RequestBody DbConnectionConfig config) {
		boolean valid = service.testConnection(config);
		if (!valid) {
			return ResponseEntity.badRequest().body("❌ Connection test failed. Please check details.");
		}
		DbConnectionConfig saved = configRepository.save(config);
		return ResponseEntity.ok(saved);
	}

	/**
	 * List all DB configs
	 */
	@GetMapping("/config/fetchAll")
	public ResponseEntity<List<DbConnectionConfig>> listAll() {
		return ResponseEntity.ok(configRepository.findAll());
	}

	/**
	 * Get config by ID
	 */
	@GetMapping("/config/{id}")
	public ResponseEntity<DbConnectionConfig> getById(@PathVariable Long id) {
		return configRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	/**
	 * Update existing DB config (with test)
	 */
	@PutMapping("/config/{id}")
	public ResponseEntity<?> update(@PathVariable Long id, @RequestBody DbConnectionConfig updated) {
		return configRepository.findById(id).map(existing -> {
			boolean valid = service.testConnection(updated);
			if (!valid) {
				return ResponseEntity.badRequest().body("❌ Connection test failed. Update aborted.");
			}
			existing.setDbType(updated.getDbType());
			existing.setUrl(updated.getUrl());
			existing.setUsername(updated.getUsername());
			existing.setPassword(updated.getPassword());
			existing.setSchemaName(updated.getSchemaName());
			existing.setDialect(updated.getDialect());
			return ResponseEntity.ok(configRepository.save(existing));
		}).orElse(ResponseEntity.notFound().build());
	}

	/**
	 * Delete config
	 */
	@DeleteMapping("/config/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		configRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/tables")
	public ResponseEntity<List<String>> listTables(@RequestBody DbConnectionConfig config) {
		return ResponseEntity.ok(service.listTables(config));
	}

	@PostMapping("/tables-with-attributes")
	public ResponseEntity<Map<String, List<BusinessAttributeDTO>>> getTablesWithAttributes(
			@RequestBody DbConnectionConfig config) {
		return ResponseEntity.ok(metadataService.getTablesWithAttributes(config));
	}

	@GetMapping("/health-check")
	public ResponseEntity<String> healthCheck() {
		return ResponseEntity.ok("All Ok!!");
	}
}
