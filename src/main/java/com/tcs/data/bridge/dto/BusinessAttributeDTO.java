package com.tcs.data.bridge.dto;

public class BusinessAttributeDTO {

	private String displayName; // Default: prettified column name
	private String columnName;
	private String dataType;
	private boolean isFilterable;
	private boolean isSelectable;
	private boolean isPrimaryKey;

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getColumnName() {
		return columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public String getDataType() {
		return dataType;
	}

	public void setDataType(String dataType) {
		this.dataType = dataType;
	}

	public boolean isFilterable() {
		return isFilterable;
	}

	public void setFilterable(boolean isFilterable) {
		this.isFilterable = isFilterable;
	}

	public boolean isSelectable() {
		return isSelectable;
	}

	public void setSelectable(boolean isSelectable) {
		this.isSelectable = isSelectable;
	}

	public boolean isPrimaryKey() {
		return isPrimaryKey;
	}

	public void setPrimaryKey(boolean isPrimaryKey) {
		this.isPrimaryKey = isPrimaryKey;
	}

}
