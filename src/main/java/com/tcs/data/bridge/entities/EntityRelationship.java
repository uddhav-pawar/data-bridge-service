package com.tcs.data.bridge.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "entity_relationship")
public class EntityRelationship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long fromEntityId;   // e.g., Customer
    private Long toEntityId;     // e.g., Orders
    private String joinType;     // INNER, LEFT, RIGHT
    private String joinCondition;// e.g., "customer.id = orders.customer_id"
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getFromEntityId() {
		return fromEntityId;
	}
	public void setFromEntityId(Long fromEntityId) {
		this.fromEntityId = fromEntityId;
	}
	public Long getToEntityId() {
		return toEntityId;
	}
	public void setToEntityId(Long toEntityId) {
		this.toEntityId = toEntityId;
	}
	public String getJoinType() {
		return joinType;
	}
	public void setJoinType(String joinType) {
		this.joinType = joinType;
	}
	public String getJoinCondition() {
		return joinCondition;
	}
	public void setJoinCondition(String joinCondition) {
		this.joinCondition = joinCondition;
	}
    
    
}
