package com.tcs.data.bridge.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "entity_master")
public class EntityMaster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String entityName;      // e.g., Customer
    private String tableName;       // e.g., customer_tbl
    private String schemaName;      // e.g., public
    private String dbConfigId;      // link to DbConnectionConfig
    
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getEntityName() {
		return entityName;
	}
	public void setEntityName(String entityName) {
		this.entityName = entityName;
	}
	public String getTableName() {
		return tableName;
	}
	public void setTableName(String tableName) {
		this.tableName = tableName;
	}
	public String getSchemaName() {
		return schemaName;
	}
	public void setSchemaName(String schemaName) {
		this.schemaName = schemaName;
	}
	public String getDbConfigId() {
		return dbConfigId;
	}
	public void setDbConfigId(String dbConfigId) {
		this.dbConfigId = dbConfigId;
	}
    
    
}
