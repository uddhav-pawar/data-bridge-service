package com.tcs.data.bridge.dto;

import java.util.List;

public class QueryRequest {

	private String entity; // Base entity name
	private List<String> select; // List of business attributes
	private List<Filter> filters; // Conditions
	private List<String> joinEntities; // Entities to join
	private List<String> orderBy; // Order by clause

	// ✅ Nested Filter DTO
	public static class Filter {
		private String attribute; // e.g. "Age"
		private String operator; // e.g. ">", "="
		private String value; // e.g. "25"

		// Getters and setters
		public String getAttribute() {
			return attribute;
		}

		public void setAttribute(String attribute) {
			this.attribute = attribute;
		}

		public String getOperator() {
			return operator;
		}

		public void setOperator(String operator) {
			this.operator = operator;
		}

		public String getValue() {
			return value;
		}

		public void setValue(String value) {
			this.value = value;
		}
	}

	// Getters and setters
	public String getEntity() {
		return entity;
	}

	public void setEntity(String entity) {
		this.entity = entity;
	}

	public List<String> getSelect() {
		return select;
	}

	public void setSelect(List<String> select) {
		this.select = select;
	}

	public List<Filter> getFilters() {
		return filters;
	}

	public void setFilters(List<Filter> filters) {
		this.filters = filters;
	}

	public List<String> getJoinEntities() {
		return joinEntities;
	}

	public void setJoinEntities(List<String> joinEntities) {
		this.joinEntities = joinEntities;
	}

	public List<String> getOrderBy() {
		return orderBy;
	}

	public void setOrderBy(List<String> orderBy) {
		this.orderBy = orderBy;
	}
}
